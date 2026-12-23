import contextlib
import io
from pathlib import Path
import tempfile
import unittest

from deploy.check_build import check_build, check_release
from deploy.receiver import Refused
from deploy.tests.artifacts import plugin, zipped


class Release(unittest.TestCase):
    def test_regular_build_and_prerelease_allow_development_versions(self):
        for event in (
            {},
            {"release": {"draft": True}},
            {"release": {"draft": False, "prerelease": True, "tag_name": "1.8.2-rc"}},
        ):
            check_release(event, "1.8.2")

    def test_stable_release_is_bound_to_the_tested_version(self):
        published = {
            "action": "published",
            "release": {"draft": False, "prerelease": False, "tag_name": "1.8.2"},
        }
        check_release(published, "1.8.2")
        with self.assertRaises(Refused):
            check_release(published, "1.8.1")
        with self.assertRaises(Refused):
            check_release(dict(published, action="edited"), "1.8.2")
        with self.assertRaises(Refused):
            check_release(
                {"action": "published", "release": dict(published["release"], tag_name="v1.8.2")},
                "1.8.2",
            )


class BuildFiles(unittest.TestCase):
    def setUp(self):
        directory = tempfile.TemporaryDirectory()
        self.addCleanup(directory.cleanup)
        self.root = Path(directory.name)
        self.jar = self.root / "build/libs/AugmentBrawl-2.0.4.jar"
        self.icons = self.root / "build/distributions/AugmentBrawl-Icons-2.0.4.zip"
        self.jar.parent.mkdir(parents=True)
        self.icons.parent.mkdir(parents=True)
        pack = zipped({"pack.mcmeta": b"{}"})
        self.jar.write_bytes(plugin("2.0.4", pack))
        self.icons.write_bytes(pack)

    def test_jar_and_matching_pack_are_sufficient(self):
        event = {
            "action": "published",
            "release": {"draft": False, "prerelease": False, "tag_name": "2.0.4"},
        }
        output = io.StringIO()
        with contextlib.redirect_stdout(output):
            check_build(self.root, event)
        self.assertIn("JAR SHA-256", output.getvalue())
        self.assertIn("Resource pack SHA-1", output.getvalue())

    def test_mismatched_pack_fails_even_if_both_are_valid_archives(self):
        self.icons.write_bytes(zipped({"pack.mcmeta": b'{"pack": {}}'}))
        with self.assertRaisesRegex(Refused, "Pack mismatch"):
            check_build(self.root, {})

    def test_duplicate_plugin_fails(self):
        self.jar.with_name("AugmentBrawl-2.0.3.jar").write_bytes(self.jar.read_bytes())
        with self.assertRaisesRegex(Refused, "Expected one plugin"):
            check_build(self.root, {})
