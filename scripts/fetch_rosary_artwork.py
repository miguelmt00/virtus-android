#!/usr/bin/env python3
"""Fetch the first approved CC0/Open Access Rosary paintings into Android resources.

The original source URLs and rights are documented in CURADORIA_IMAGENS_SANTO_TERCO.md.
Images are downloaded only during the trusted GitHub Actions workflow, normalized
without cropping, and then committed to the feature branch by that workflow.
"""
from __future__ import annotations

import hashlib
import io
import time
import urllib.error
import urllib.request
from pathlib import Path

from PIL import Image, ImageOps

ROOT = Path(__file__).resolve().parents[1]
OUTPUT = ROOT / "app/src/main/res/drawable-nodpi"
MAX_EDGE = 1600
USER_AGENT = "VIRTUS-Android/0.4.4 (open-access sacred artwork packaging)"

ARTWORK = {
    "mystery_joyful_1.jpg": {
        "title": "The Annunciation — Philippe de Champaigne",
        "url": "https://images.metmuseum.org/CRDImages/ep/original/DT5656.jpg",
    },
    "mystery_joyful_3.jpg": {
        "title": "The Adoration of the Shepherds — El Greco",
        "url": "https://images.metmuseum.org/CRDImages/ep/original/DP123919.jpg",
    },
    "mystery_luminous_1.jpg": {
        "title": "The Baptism of Christ — Sébastien Bourdon",
        "url": "https://images.metmuseum.org/CRDImages/ep/original/DT10696.jpg",
    },
    "mystery_luminous_5.jpg": {
        "title": "The Last Supper — Sebastiano Ricci",
        "url": "https://api.nga.gov/iiif/0db8b561-cb20-4940-bc13-3cf247f9c078/full/full/0/default.jpg?attachment_filename=the_last_supper_1943.4.32.jpg",
    },
    "mystery_glorious_1.jpg": {
        "title": "The Resurrection of Christ — Johann König",
        "url": "https://openaccess-cdn.clevelandart.org/2017.192/2017.192_print.jpg",
    },
    "mystery_glorious_5.jpg": {
        "title": "The Coronation of the Virgin — Annibale Carracci",
        "url": "https://images.metmuseum.org/CRDImages/ep/original/DP-27033-001.jpg",
    },
}


def download(url: str) -> bytes:
    request = urllib.request.Request(
        url,
        headers={"User-Agent": USER_AGENT, "Accept": "image/jpeg,image/*;q=0.9,*/*;q=0.8"},
    )
    last_error: Exception | None = None
    for attempt in range(1, 6):
        try:
            with urllib.request.urlopen(request, timeout=45) as response:
                content_type = response.headers.get("Content-Type", "").lower()
                data = response.read()
                if "image/" not in content_type or not data.startswith(b"\xff\xd8"):
                    raise ValueError(f"Expected JPEG image, received {content_type or 'unknown content type'}")
                return data
        except (urllib.error.URLError, TimeoutError, ValueError) as exc:
            last_error = exc
            if attempt == 5:
                break
            time.sleep(attempt * 3)
    raise RuntimeError(f"Unable to download {url}: {last_error}") from last_error


def optimize(filename: str, data: bytes) -> tuple[int, int, str]:
    with Image.open(io.BytesIO(data)) as source:
        image = ImageOps.exif_transpose(source).convert("RGB")
        image.thumbnail((MAX_EDGE, MAX_EDGE), Image.Resampling.LANCZOS)
        output = io.BytesIO()
        image.save(output, format="JPEG", quality=88, optimize=True, progressive=True, subsampling=0)
        optimized = output.getvalue()

    destination = OUTPUT / filename
    destination.parent.mkdir(parents=True, exist_ok=True)
    destination.write_bytes(optimized)
    digest = hashlib.sha256(optimized).hexdigest()
    return image.width, image.height, digest


def main() -> None:
    OUTPUT.mkdir(parents=True, exist_ok=True)
    downloaded = 0
    reused = 0

    for filename, metadata in ARTWORK.items():
        destination = OUTPUT / filename
        if destination.is_file():
            try:
                with Image.open(destination) as existing:
                    if existing.format != "JPEG":
                        raise ValueError(f"{destination} is not a JPEG")
                    existing.verify()
                print(f"{filename}: using verified local image; {metadata['title']}")
                reused += 1
                continue
            except (OSError, ValueError):
                destination.unlink(missing_ok=True)

        data = download(metadata["url"])
        width, height, digest = optimize(filename, data)
        print(f"{filename}: {width}x{height}; {len(data)} source bytes; SHA-256 {digest}; {metadata['title']}")
        downloaded += 1

    print(
        f"Prepared {len(ARTWORK)} approved local Rosary images "
        f"({reused} reused, {downloaded} downloaded) in {OUTPUT.relative_to(ROOT)}"
    )


if __name__ == "__main__":
    main()
