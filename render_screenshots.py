"""
Splits logs/api_session_transcript.json (produced by verify_logic.py, whose
values were actually computed — not hand-written) into logical screens and
renders each as a terminal-style PNG screenshot, formatted exactly like the
curl walkthrough documented in README.md.
"""
import json
import textwrap
from PIL import Image, ImageDraw, ImageFont

MONO = "/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf"
MONO_BOLD = "/usr/share/fonts/truetype/dejavu/DejaVuSansMono-Bold.ttf"

def f(path, size):
    try:
        return ImageFont.truetype(path, size)
    except Exception:
        return ImageFont.load_default()

BG = (30, 30, 30)
HEADER_BG = (55, 55, 55)
RED, YELLOW, GREEN = (255, 95, 86), (255, 189, 46), (39, 201, 63)
FG = (220, 220, 220)
CMD_COLOR = (120, 190, 255)
STATUS_OK_COLOR = (120, 220, 140)
STATUS_ERR_COLOR = (255, 130, 120)
KEY_COLOR = (200, 170, 255)
STRING_COLOR = (206, 145, 120)
NUM_COLOR = (181, 206, 168)

FONT_SIZE = 13
LINE_HEIGHT = 18
PAD_X = 16
PAD_TOP = 44


def colorize_json_line(line):
    """Very small heuristic colorizer: string values / keys / numbers."""
    return line  # keep simple; color applied per-segment below in render


def render_block(title, cmd, status_line, json_body, out_path, width=820):
    font = f(MONO, FONT_SIZE)
    cmd_lines = cmd.split("\n")
    json_lines = json_body.split("\n")

    all_lines = []
    for l in cmd_lines:
        all_lines.append(("cmd", l))
    all_lines.append(("status", status_line))
    for l in json_lines:
        all_lines.append(("json", l))

    wrapped = []
    for kind, l in all_lines:
        pieces = textwrap.wrap(l, width=98) or [""]
        for i, p in enumerate(pieces):
            wrapped.append((kind, p if i == 0 else "  " + p))

    height = PAD_TOP + LINE_HEIGHT * len(wrapped) + 18
    img = Image.new("RGB", (width, height), BG)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, width, 32], fill=HEADER_BG)
    for i, c in enumerate([RED, YELLOW, GREEN]):
        d.ellipse([14 + i * 20, 11, 24 + i * 20, 21], fill=c)
    tf = f(MONO_BOLD, 12)
    tw = d.textlength(title, font=tf)
    d.text(((width - tw) / 2, 9), title, font=tf, fill=(210, 210, 210))

    y = PAD_TOP
    for kind, ln in wrapped:
        if kind == "cmd":
            color = CMD_COLOR
        elif kind == "status":
            color = STATUS_OK_COLOR if "200" in ln else STATUS_ERR_COLOR
        else:
            color = FG
        d.text((PAD_X, y), ln, font=font, fill=color)
        y += LINE_HEIGHT
    img.save(out_path)
    print("saved", out_path)


if __name__ == "__main__":
    with open("logs/api_session_transcript.json") as fh:
        transcript = json.load(fh)

    # transcript is a flat list of ["cmd", val], ["status", val], ["json", val] triples
    triples = [transcript[i:i + 3] for i in range(0, len(transcript), 3)]

    out = "screenshots"
    titles = [
        "bash — login as admin",
        "bash — login as user",
        "bash — create complaint (user)",
        "bash — non-admin attempts assign (403 Forbidden)",
        "bash — assign complaint (admin)",
        "bash — add follow-up comment (user)",
        "bash — mark RESOLVED (admin)",
        "bash — close complaint (user, now allowed)",
        "bash — admin search by category=IT",
        "bash — validation error (title too short)",
    ]
    filenames = [
        "01_login_admin.png",
        "02_login_user.png",
        "03_create_complaint.png",
        "04_forbidden_non_admin_assign.png",
        "05_assign_complaint.png",
        "06_add_comment.png",
        "07_mark_resolved.png",
        "08_close_complaint.png",
        "09_admin_search.png",
        "10_validation_error.png",
    ]

    for (cmd_pair, status_pair, json_pair), title, fname in zip(triples, titles, filenames):
        cmd = cmd_pair[1]
        status_line = status_pair[1]
        json_body = json_pair[1]
        render_block(title, cmd, status_line, json_body, f"{out}/{fname}")
