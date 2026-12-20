const { copyFileSync, existsSync, mkdirSync, readFileSync, rmSync, writeFileSync } = require("node:fs");
const { join, posix, resolve } = require("node:path");
const markdown = require("markdown-it")();

const website = resolve(__dirname, "..");
const root = resolve(website, "..");
const output = join(website, "docs");
const sources = new Map([
  ["README.md", ["readme.html", "Project README"]],
  ["docs/VISION.md", ["vision.html", "Project vision"]],
  ["docs/ARCHITECTURE.md", ["architecture.html", "Architecture"]],
  ["docs/RETROSPECTIVE.md", ["retrospective.html", "Retrospective"]],
  ["CONTRIBUTING.md", ["contributing.html", "Team agreement"]],
].filter(([source]) => existsSync(join(root, source))));
const repository = "https://code.cs.umanitoba.ca/3350/comp3350-fall2026/a03-g02-cashyy/-/blob/main/";

markdown.renderer.rules.table_open = () => '<div class="doc-table" tabindex="0" role="region" aria-label="Data table"><table>\n';
markdown.renderer.rules.table_close = () => "</table></div>\n";

const renderFence = markdown.renderer.rules.fence;
markdown.renderer.rules.fence = (tokens, index, options, env, renderer) => {
  const diagram = tokens[index].meta?.diagram;
  if (!diagram) {
    return renderFence(tokens, index, options, env, renderer);
  }
  return `<figure class="doc-diagram"><a href="${diagram}" target="_blank" rel="noopener">` +
    `<img src="${diagram}" alt="${env.title} diagram"></a></figure>\n`;
};

async function renderDocument(mermaid, source, page, title) {
  const env = { title };
  const tokens = markdown.parse(readFileSync(join(root, source), "utf8"), env);
  const diagrams = tokens.filter((token) => token.type === "fence" && token.info.trim() === "mermaid");
  for (const [index, token] of diagrams.entries()) {
    const id = `${posix.basename(page, ".html")}-diagram-${index + 1}`;
    const diagram = `${id}.svg`;
    const { svg } = await mermaid.render(id, token.content);
    writeFileSync(join(output, diagram), `${svg}\n`);
    token.meta = { diagram };
  }

  for (const token of tokens.flatMap((block) => block.children ?? [])) {
    const image = token.type === "image";
    if (!image && token.type !== "link_open") continue;
    const attr = image ? "src" : "href";
    const url = token.attrGet(attr);
    if (!url || url.startsWith("#")) continue;
    if (/^(?:[a-z][a-z\d+.-]*:|\/\/)/i.test(url)) {
      if (!image) {
        token.attrSet("target", "_blank");
        token.attrSet("rel", "noopener");
      }
      continue;
    }
    const [relative, hash] = url.split("#");
    const path = posix.join(posix.dirname(source), decodeURIComponent(relative));
    if (image) {
      const file = posix.basename(page, ".html") + "-" + posix.basename(path);
      copyFileSync(join(root, path), join(output, file));
      token.attrSet("src", file);
    } else if (sources.has(path)) {
      token.attrSet("href", sources.get(path)[0] + (hash ? "#" + hash : ""));
    } else if (path === "website/index.html") {
      token.attrSet("href", "../index.html");
      token.attrSet("target", "_top");
    } else {
      token.attrSet("href", repository + url.replace(relative, path));
      token.attrSet("target", "_blank");
      token.attrSet("rel", "noopener");
    }
  }
  const rendered = markdown.renderer.render(tokens, markdown.options, env);
  writeFileSync(join(output, page), `<!doctype html>
<!-- Generated from ${source} by website/scripts/build-docs.cjs. -->
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>${title} | Cashyy</title>
  <link rel="stylesheet" href="../assets/styles.css">
</head>
<body>
  <main class="documentation">
${rendered.trimEnd()}
  </main>
  <script>
    if (window.parent !== window) {
      document.addEventListener("keydown", (event) => {
        if (event.key === "Escape") window.parent.postMessage("cashyy-close-document", "*");
      });
    }
  </script>
</body>
</html>
`);
}

async function build() {
  const { default: mermaid } = await import("mermaid");
  mermaid.initialize({ theme: "neutral", startOnLoad: false });
  rmSync(output, { recursive: true, force: true });
  mkdirSync(output, { recursive: true });
  for (const [source, [page, title]] of sources) {
    await renderDocument(mermaid, source, page, title);
  }
}

build().catch((error) => {
  console.error(error);
  process.exitCode = 1;
});
