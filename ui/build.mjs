import * as esbuild from 'esbuild';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const templatePath = path.join(__dirname, 'index.html');
const entryPath = path.join(__dirname, 'src', 'main.ts');
const outPath = path.resolve(__dirname, '..', 'src', 'main', 'resources', 'static', 'd20-app.html');

const result = await esbuild.build({
  entryPoints: [entryPath],
  bundle: true,
  minify: true,
  format: 'iife',
  target: ['es2020'],
  write: false,
});

const bundledJs = result.outputFiles[0].text.replace(/<\/script>/gi, '<\\/script>');
const template = fs.readFileSync(templatePath, 'utf8');
const html = template.replace('<!-- INLINE_SCRIPT -->', () => `<script>${bundledJs}</script>`);

fs.mkdirSync(path.dirname(outPath), { recursive: true });
fs.writeFileSync(outPath, html, 'utf8');
console.log(`Built ${outPath} (${(Buffer.byteLength(html, 'utf8') / 1024).toFixed(1)} KiB)`);
