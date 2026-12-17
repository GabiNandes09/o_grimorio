// Gera seed.v2.json a partir de seed.json (v1).
//
// v1: um documento por (crítico x categoria)  -> campo categoryId
// v2: um documento por crítico, com a lista de categorias -> campo categoryIds
//
// Dois críticos são o "mesmo" quando têm o mesmo tipo, nome e efeito
// (ignorando maiúsculas/minúsculas e espaços nas pontas).
//
// Uso: node build-seed-v2.mjs

import { readFileSync, writeFileSync } from 'node:fs';

const v1 = JSON.parse(readFileSync(new URL('./seed.json', import.meta.url), 'utf8'));

const norm = (s) => s.trim().toLowerCase();
const groups = new Map();

for (const c of v1.criticals) {
  const key = `${c.typeId}|${norm(c.name)}|${norm(c.effect)}`;
  const g = groups.get(key);
  if (g) {
    g.categoryIds.add(c.categoryId);
    g.sourceIds.push(c.id);
    // Avisa se o texto original difere (só caixa/espaços) entre as linhas fundidas.
    if (g.name !== c.name || g.effect !== c.effect) {
      console.warn(`Texto diferente entre linhas fundidas: ${g.sourceIds.join(', ')}`);
    }
  } else {
    groups.set(key, {
      name: c.name.trim(),
      effect: c.effect.trim(),
      typeId: c.typeId,
      categoryIds: new Set([c.categoryId]),
      sourceIds: [c.id],
    });
  }
}

const SEED_AUTHOR = { uid: 'seed', email: null, displayName: 'Importação inicial' };

const pad = (n) => String(n).padStart(3, '0');
const criticals = [...groups.values()].map((g, i) => ({
  id: `c${pad(i + 1)}`,
  name: g.name,
  effect: g.effect,
  typeId: g.typeId,
  categoryIds: [...g.categoryIds].sort((a, b) => a - b),
  active: true,
  // createdAt/updatedAt são preenchidos com o horário do servidor no upload.
  createdBy: SEED_AUTHOR,
  updatedBy: SEED_AUTHOR,
  migratedFrom: g.sourceIds,
}));

// Verificações: nada se perde na fusão.
const pairsV1 = new Set(v1.criticals.map((c) => `${c.typeId}|${norm(c.name)}|${norm(c.effect)}|${c.categoryId}`));
const pairsV2 = new Set(
  criticals.flatMap((c) => c.categoryIds.map((cat) => `${c.typeId}|${norm(c.name)}|${norm(c.effect)}|${cat}`)),
);
if (pairsV1.size !== pairsV2.size || [...pairsV1].some((p) => !pairsV2.has(p))) {
  throw new Error('Verificação falhou: v2 não cobre exatamente as mesmas combinações da v1.');
}

writeFileSync(
  new URL('./seed.v2.json', import.meta.url),
  JSON.stringify({ types: v1.types, categories: v1.categories, criticals }, null, 2) + '\n',
);

console.log(`v1: ${v1.criticals.length} linhas -> v2: ${criticals.length} críticos`);
console.log(`Combinações (tipo x categoria x crítico) preservadas: ${pairsV2.size}`);
