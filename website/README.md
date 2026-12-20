# Cashyy showcase

Open [index.html](index.html) in a browser to view the static project presentation. The site includes the demo recording and rendered project documents.

## Updating the markdown docs

With Node.js 20 or newer and npm installed, run these commands from the Cashyy repository root:

```sh
npm ci --prefix website
npm run --prefix website build:docs
```

Run `npm ci` on a fresh checkout or whenever the lockfile changes. Edit the source Markdown in the repository root or `docs/`, then rerun `build:docs`. The command replaces the generated pages and assets in `website/docs/`, clearing files that are no longer used.
