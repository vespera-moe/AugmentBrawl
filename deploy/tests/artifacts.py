import io
from zipfile import ZipFile


def zipped(files):
    buf = io.BytesIO()
    with ZipFile(buf, "w") as zip_file:
        for name, data in files.items():
            zip_file.writestr(name, data)
    return buf.getvalue()


def plugin(version, pack, main="moe.vespera.augmentbrawl.AugmentBrawl", class_name=None):
    info = f"name: AugmentBrawl\nversion: '{version}'\nmain: {main}\n"
    return zipped(
        {
            "plugin.yml": info,
            "brawl-icons.zip": pack,
            (class_name or main).replace(".", "/") + ".class": b"test",
        }
    )
