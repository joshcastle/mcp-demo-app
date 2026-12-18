# Forge Your Own AI Arsenal — Slidev Deck

Interactive 31-slide developer presentation covering **Model Context Protocol (MCP)** fundamentals and all workshop modules from [`../instructor-resources/instructor-notes.md`](../instructor-resources/instructor-notes.md).

## Prerequisites

- **Node.js 22.22+** and **npm** *(on Windows PowerShell if execution policy blocks `npm.ps1`, use `npm.cmd`)*

## Run Locally

Run from `slides/` (or from the repo root with `npm --prefix slides ...`):

```bash
# Install dependencies (first time)
npm install

# Start interactive dev server and open browser (default: http://localhost:3030)
npm run dev

# Start dev server without auto-opening a browser tab
npm run serve
```

### Presenter Shortcuts & Views

- **Next / Previous:** `Space` / `ArrowRight` / `ArrowLeft`
- **Presenter View (with runbook notes & timer):** press `P` or visit `http://localhost:3030/presenter/`
- **Slide Overview:** press `O` or visit `http://localhost:3030/overview/`
- **Drawing Mode:** press `C`
- **Browser Exporter:** visit `http://localhost:3030/export/`

## Generate Static Build & Exports

```bash
# Build static SPA into slides/dist/
npm run build

# Build for a subpath (such as GitHub Pages: /<repo-name>/)
npm run build -- --base /mcp-demo-app/

# Build and preview the generated SPA locally
npm run build -- --serve

# Export a single self-contained HTML file (no Playwright required)
npm run export -- --format html --output forge-mcp-slides.html

# Export PDF / PowerPoint (requires playwright-chromium: npm install -D playwright-chromium)
npm run export
npm run export -- --with-clicks
npm run export -- --format pptx
npm run export -- --format pptx-editable
```

## Host on GitHub Pages

1. Open your repository on GitHub → **Settings → Pages** → set **Source** to **GitHub Actions**.
2. Add `.github/workflows/deploy-slides.yml` at the repository root (see the full workflow snippet in the root [`README.md`](../README.md#3-host-on-github-pages)).
3. Ensure the build step sets the repository subpath:
   ```bash
   npm run build -- --base /${{ github.event.repository.name }}/
   ```
   and uploads `slides/dist` with `actions/upload-pages-artifact@v3`.
4. Push to `main` (or trigger the workflow via `workflow_dispatch`) to publish at `https://<github-username>.github.io/<repo-name>/`.
