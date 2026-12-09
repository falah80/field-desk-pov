#!/usr/bin/env python3
"""Wrap chapter fragments into the Field Desk playbook."""

from pathlib import Path

ROOT = Path(__file__).resolve().parent
CONTENT = ROOT / "content"

PAGES = [
    ("index.html", "Start", "Series", "A Virtual Appliance proof of value, from first boot to the playback"),
    ("license.html", "License", "Before you install", "The license file the appliance will actually accept"),
    ("appliance.html", "Virtual Appliance", "Week 1", "Install the Virtual Appliance on the Demo profile"),
    ("field-desk.html", "Field Desk", "Week 1", "Stand up the sample order desk the agents will monitor"),
    ("java.html", "Java agent", "Week 2", "Show application flow, a slow transaction, and a real exception"),
    ("server.html", "Server visibility", "Week 2", "Tie the order desk to the host it runs on"),
    ("browser.html", "Browser RUM", "Week 3", "See the buyer’s page experience on the same transactions"),
    ("database.html", "Database", "Week 3", "Follow the slow report into MySQL"),
    ("business.html", "Business impact", "Week 4", "Capture buyer and price data, then build the executive view"),
    ("playback.html", "Playback", "Week 4", "Present the proof of value in 45 minutes"),
]


def nav(current: str) -> str:
    items = []
    for filename, label, _section, _title in PAGES:
        current_attr = ' aria-current="page"' if filename == current else ""
        items.append(f'<a class="nav" href="{filename}"{current_attr}>{label}</a>')
    return "\n".join(items)


def pager(index: int) -> str:
    parts = []
    if index > 0:
        filename, label, _, _ = PAGES[index - 1]
        parts.append(f'<a href="{filename}"><small>Previous</small>{label}</a>')
    else:
        parts.append("<span></span>")
    if index < len(PAGES) - 1:
        filename, label, _, _ = PAGES[index + 1]
        parts.append(f'<a href="{filename}"><small>Next</small>{label}</a>')
    else:
        parts.append("<span></span>")
    return "\n".join(parts)


def render(index: int) -> str:
    filename, label, section, title = PAGES[index]
    body = (CONTENT / filename).read_text(encoding="utf-8")
    return f"""<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>{label} · Field Desk PoV Playbook</title>
  <link rel="stylesheet" href="css/playbook.css">
</head>
<body>
  <a class="skip" href="#chapter">Skip to chapter</a>
  <button class="menu-btn" type="button" aria-expanded="false" aria-controls="sidebar">Chapters</button>
  <div class="shell">
    <nav class="sidebar" id="sidebar" aria-label="Chapters">
      <a class="brand" href="index.html">
        <small>Splunk AppDynamics</small>
        <strong>Field Desk PoV</strong>
      </a>
      <div class="nav-label">Playbook</div>
      {nav(filename)}
    </nav>
    <main class="content" id="chapter">
      <article>
        <p class="kicker">{section}</p>
        <h1>{title}</h1>
        {body}
        <div class="pager">
          {pager(index)}
        </div>
      </article>
      <footer class="page">
        Field Desk is an independent lab application for this playbook. Product behavior follows the Splunk AppDynamics On-Premises Virtual Appliance 26.7 Standard deployment. Confirm commands against the guide for the image you downloaded. Splunk and AppDynamics are product names of their owners.
      </footer>
    </main>
  </div>
  <script src="js/playbook.js"></script>
</body>
</html>
"""


def main() -> None:
    for index, (filename, _, _, _) in enumerate(PAGES):
        (ROOT / filename).write_text(render(index), encoding="utf-8")
        print(filename)


if __name__ == "__main__":
    main()
