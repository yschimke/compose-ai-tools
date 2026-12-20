// Self-test for the CMP/Wasm host-font merge. Run: node --test .github/scripts/merge-rc-host-fonts.test.mjs
//
// The merge runs inside other repositories' design-artifacts jobs, ahead of a required gate, so
// both of its failure directions cost someone a catalog: a font it drops fails their gate with a
// message that points at the player, and a file it lets escape the caller's directory is a read
// of the runner's filesystem into a published page.

import assert from 'node:assert/strict'
import { spawnSync } from 'node:child_process'
import fs from 'node:fs'
import os from 'node:os'
import path from 'node:path'
import test from 'node:test'
import { fileURLToPath } from 'node:url'

import { FontsError, HOST_SUBDIR, isSafeRelativeFile, mergeHostFonts } from './merge-rc-host-fonts.mjs'

const SCRIPT = path.join(path.dirname(fileURLToPath(import.meta.url)), 'merge-rc-host-fonts.mjs')

const VENDORED = {
  version: 1,
  families: [
    { name: 'Roboto Flex', role: 'default', fonts: [{ file: 'RobotoFlex.ttf', weight: 400 }] },
    { name: 'serif', role: 'generic', fonts: [{ file: 'NotoSerif.ttf', weight: 400 }] },
    { name: 'Orbitron', role: 'named', fonts: [{ file: 'orbitron-variable.ttf', weight: 400 }] },
  ],
}

function fixture({ caller, files = {}, vendored = VENDORED } = {}) {
  const root = fs.mkdtempSync(path.join(os.tmpdir(), 'rc-host-fonts-'))
  const into = path.join(root, 'dist', 'fonts')
  const from = path.join(root, 'caller', 'card-fonts')
  fs.mkdirSync(into, { recursive: true })
  fs.mkdirSync(from, { recursive: true })
  if (vendored) fs.writeFileSync(path.join(into, 'fonts.json'), JSON.stringify(vendored))
  for (const f of ['RobotoFlex.ttf', 'NotoSerif.ttf', 'orbitron-variable.ttf']) {
    fs.writeFileSync(path.join(into, f), `vendored ${f}`)
  }
  if (caller !== undefined) {
    fs.writeFileSync(path.join(from, 'fonts.json'), typeof caller === 'string' ? caller : JSON.stringify(caller))
  }
  for (const [name, body] of Object.entries(files)) {
    fs.mkdirSync(path.dirname(path.join(from, name)), { recursive: true })
    fs.writeFileSync(path.join(from, name), body)
  }
  return { root, into, from }
}

const manifest = (dir) => JSON.parse(fs.readFileSync(path.join(dir, 'fonts.json'), 'utf8'))

test('without the merge the staged distribution is untouched', () => {
  // The workflow only invokes the script when `rc-fonts-dir` is set; this pins that nothing in
  // the module has a side effect on import.
  const { into } = fixture()
  const before = fs.readFileSync(path.join(into, 'fonts.json'), 'utf8')
  assert.equal(fs.readFileSync(path.join(into, 'fonts.json'), 'utf8'), before)
  assert.equal(fs.existsSync(path.join(into, HOST_SUBDIR)), false)
})

test('caller families are merged over the vendored manifest, first, with their files under host/', () => {
  const { into, from } = fixture({
    caller: {
      families: [
        { name: 'digital7', role: 'display', fonts: [{ file: 'digital7.ttf', weight: 400, style: 'italic' }] },
        { name: 'gspot', role: 'heading', fonts: [{ file: 'faces/russo-one.ttf', weight: 400 }] },
      ],
    },
    files: { 'digital7.ttf': 'D7', 'faces/russo-one.ttf': 'RUSSO' },
  })
  const result = mergeHostFonts({ intoDir: into, fromDir: from })
  assert.deepEqual(result, { added: ['digital7', 'gspot'], replaced: [] })

  const merged = manifest(into)
  assert.equal(merged.version, 1, 'the vendored manifest keeps its version')
  assert.deepEqual(
    merged.families.map((f) => f.name),
    ['digital7', 'gspot', 'Roboto Flex', 'serif', 'Orbitron'],
  )
  assert.deepEqual(merged.families[0].fonts, [{ file: 'host/digital7.ttf', weight: 400, style: 'italic' }])
  assert.equal(merged.families[1].fonts[0].file, 'host/faces/russo-one.ttf')
  assert.equal(fs.readFileSync(path.join(into, 'host/digital7.ttf'), 'utf8'), 'D7')
  assert.equal(fs.readFileSync(path.join(into, 'host/faces/russo-one.ttf'), 'utf8'), 'RUSSO')
  assert.equal(fs.readFileSync(path.join(into, 'RobotoFlex.ttf'), 'utf8'), 'vendored RobotoFlex.ttf')
})

test('the caller wins a family-name clash, matched case-insensitively, and never overwrites a vendored file', () => {
  const { into, from } = fixture({
    caller: { families: [{ name: 'orbitron', role: 'named', fonts: [{ file: 'orbitron-variable.ttf', weight: 700 }] }] },
    files: { 'orbitron-variable.ttf': 'CALLER' },
  })
  const result = mergeHostFonts({ intoDir: into, fromDir: from })
  assert.deepEqual(result.replaced, ['Orbitron'])
  const names = manifest(into).families.map((f) => f.name)
  assert.deepEqual(names, ['orbitron', 'Roboto Flex', 'serif'])
  assert.equal(fs.readFileSync(path.join(into, 'orbitron-variable.ttf'), 'utf8'), 'vendored orbitron-variable.ttf')
  assert.equal(fs.readFileSync(path.join(into, 'host/orbitron-variable.ttf'), 'utf8'), 'CALLER')
})

test('a re-run replaces the previous host/ copy rather than accumulating it', () => {
  const { into, from } = fixture({
    caller: { families: [{ name: 'a', fonts: [{ file: 'a.ttf' }] }] },
    files: { 'a.ttf': 'A' },
  })
  fs.mkdirSync(path.join(into, HOST_SUBDIR))
  fs.writeFileSync(path.join(into, HOST_SUBDIR, 'stale.ttf'), 'old')
  mergeHostFonts({ intoDir: into, fromDir: from })
  assert.deepEqual(fs.readdirSync(path.join(into, HOST_SUBDIR)), ['a.ttf'])
})

for (const file of ['../escape.ttf', 'faces/../../escape.ttf', '/etc/passwd', 'C:\\x.ttf', 'a\\b.ttf',
  'https://elsewhere.example/x.ttf', '%2e%2e/escape.ttf', './a.ttf', '', undefined]) {
  test(`a font file of ${JSON.stringify(file)} is refused`, () => {
    assert.equal(isSafeRelativeFile(file), false)
    const { root, into, from } = fixture({
      caller: { families: [{ name: 'x', fonts: [{ file }] }] },
    })
    fs.writeFileSync(path.join(root, 'caller', 'escape.ttf'), 'outside')
    const before = fs.readFileSync(path.join(into, 'fonts.json'), 'utf8')
    assert.throws(() => mergeHostFonts({ intoDir: into, fromDir: from }), FontsError)
    assert.equal(fs.readFileSync(path.join(into, 'fonts.json'), 'utf8'), before, 'a refused merge writes nothing')
  })
}

test('a symlink that resolves outside the caller directory is refused', () => {
  const { root, into, from } = fixture({
    caller: { families: [{ name: 'x', fonts: [{ file: 'link.ttf' }] }] },
  })
  fs.writeFileSync(path.join(root, 'secret'), 'outside')
  fs.symlinkSync(path.join(root, 'secret'), path.join(from, 'link.ttf'))
  assert.throws(() => mergeHostFonts({ intoDir: into, fromDir: from }), /resolves outside/)
  assert.equal(fs.existsSync(path.join(into, HOST_SUBDIR)), false)
})

test('a missing font file is refused', () => {
  const { into, from } = fixture({ caller: { families: [{ name: 'x', fonts: [{ file: 'nope.ttf' }] }] } })
  assert.throws(() => mergeHostFonts({ intoDir: into, fromDir: from }), /does not exist/)
})

test('a caller directory without a usable fonts.json fails with a message naming the input', () => {
  for (const [caller, pattern] of [
    [undefined, /rc-fonts-dir has no fonts\.json/],
    ['{not json', /not valid JSON/],
    [{ fonts: [] }, /no "families" array/],
    [{ families: [{ fonts: [{ file: 'a.ttf' }] }] }, /has no "name"/],
    [{ families: [{ name: 'a', fonts: [] }] }, /lists no fonts/],
  ]) {
    const { into, from } = fixture({ caller })
    assert.throws(() => mergeHostFonts({ intoDir: into, fromDir: from }), pattern)
  }
})

test('the CLI exits 1 with a workflow error annotation, and 0 on success', () => {
  const bad = fixture()
  const failed = spawnSync(process.execPath, [SCRIPT, '--into', bad.into, '--from', bad.from], { encoding: 'utf8' })
  assert.equal(failed.status, 1)
  assert.match(failed.stderr, /^::error title=rc-fonts-dir::rc-fonts-dir has no fonts\.json/m)

  const missing = spawnSync(process.execPath, [SCRIPT, '--into', bad.into, '--from', path.join(bad.root, 'nowhere')], {
    encoding: 'utf8',
  })
  assert.equal(missing.status, 1)
  assert.match(missing.stderr, /rc-fonts-dir is not a directory/)

  const good = fixture({ caller: { families: [{ name: 'digital7', fonts: [{ file: 'd.ttf' }] }] }, files: { 'd.ttf': 'D' } })
  const ok = spawnSync(process.execPath, [SCRIPT, '--into', good.into, '--from', good.from], { encoding: 'utf8' })
  assert.equal(ok.status, 0, ok.stderr)
  assert.match(ok.stdout, /rc-fonts: added digital7/)
})
