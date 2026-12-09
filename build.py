#!/usr/bin/env python3
"""Wrap chapter fragments into the Field Desk playbook."""

from pathlib import Path

ROOT = Path(__file__).resolve().parent
CONTENT = ROOT / "content"

# filename, nav label, series, kicker, title
PAGES = [
    ("index.html", "Start", "Virtual Appliance", "Series", "A Virtual Appliance proof of value, from first boot to the playback"),
    ("license.html", "License", "Virtual Appliance", "Before you install", "The license file the appliance will actually accept"),
    ("appliance.html", "Virtual Appliance", "Virtual Appliance", "Week 1", "Install the Virtual Appliance on the Demo profile"),
    ("field-desk.html", "Field Desk", "Virtual Appliance", "Week 1", "Stand up the sample order desk the agents will monitor"),
    ("java.html", "Java agent", "Virtual Appliance", "Week 2", "Show application flow, a slow transaction, and a real exception"),
    ("server.html", "Server visibility", "Virtual Appliance", "Week 2", "Tie the order desk to the host it runs on"),
    ("browser.html", "Browser RUM", "Virtual Appliance", "Week 3", "See the buyer’s page experience on the same transactions"),
    ("database.html", "Database", "Virtual Appliance", "Week 3", "Follow the slow report into MySQL"),
    ("business.html", "Business impact", "Virtual Appliance", "Week 4", "Capture buyer and price data, then build the executive view"),
    ("playback.html", "Playback", "Virtual Appliance", "Week 4", "Present the proof of value in 45 minutes"),
    ("onprem.html", "On-premises 26.7", "On-premises 26.7", "Classic series", "Enterprise Console, Controller, and EUM for the 26.7 releases"),
]


def nav(current: str) -> str:
    chunks = []
    seen = []
    for _filename, _label, series, _section, _title in PAGES:
        if series not in seen:
            seen.append(series)
    for series in seen:
        chunks.append(f'<div class="nav-label">{series}</div>')
        for filename, label, page_series, _section, _title in PAGES:
            if page_series != series:
                continue
            current_attr = ' aria-current="page"' if filename == current else ""
            chunks.append(f'<a class="nav" href="{filename}"{current_attr}>{label}</a>')
    return "\n".join(chunks)


def pager(index: int) -> str:
    _filename, _label, series, _section, _title = PAGES[index]
    series_indexes = [i for i, page in enumerate(PAGES) if page[2] == series]
    position = series_indexes.index(index)
    parts = []
    if position > 0:
        filename, label, _, _, _ = PAGES[series_indexes[position - 1]]
        parts.append(f'<a href="{filename}"><small>Previous</small>{label}</a>')
    else:
        parts.append("<span></span>")
    if position < len(series_indexes) - 1:
        filename, label, _, _, _ = PAGES[series_indexes[position + 1]]
        parts.append(f'<a href="{filename}"><small>Next</small>{label}</a>')
    else:
        parts.append("<span></span>")
    return "\n".join(parts)


def render(index: int) -> str:
    filename, label, series, section, title = PAGES[index]
    body = (CONTENT / filename).read_text(encoding="utf-8")
    if series == "On-premises 26.7":
        footer = "Classic on-premises series for Enterprise Console 26.7.4, Controller 26.7.3, and EUM 26.7.3. Confirm the build numbers on the downloads portal before you install. Splunk and AppDynamics are product names of their owners."
    else:
        footer = "Field Desk is an independent lab application for this playbook. Product behavior follows the Splunk AppDynamics On-Premises Virtual Appliance 26.7 Standard deployment. Confirm commands against the guide for the image you downloaded. Splunk and AppDynamics are product names of their owners."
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
        {footer}
      </footer>
    </main>
  </div>
  <script src="js/playbook.js"></script>
</body>
</html>
"""


def main() -> None:
    for index, (filename, _, _, _, _) in enumerate(PAGES):
        (ROOT / filename).write_text(render(index), encoding="utf-8")
        print(filename)


if __name__ == "__main__":
    main()
