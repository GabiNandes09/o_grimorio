// Migra a coleção `criticals` do modelo v1 (uma linha por categoria) para o v2
// (categoryIds + active + auditoria), a partir de seed.v2.json.
//
// ATENÇÃO: APAGA todos os documentos atuais de `criticals` e grava os do seed.v2.json.
// O app só funciona depois disso se estiver na versão que lê `categoryIds` e filtra `active`.
// Rode junto com a publicação das regras v2 e do app novo.
//
// Uso (na pasta firebase/seed):
//   $env:GOOGLE_APPLICATION_CREDENTIALS = "C:\caminho\serviceAccount.json"
//   node migrate-v2.mjs            # simulação: só mostra o que faria
//   node migrate-v2.mjs --yes      # executa

import { readFileSync } from 'node:fs';
import { initializeApp, applicationDefault } from 'firebase-admin/app';
import { getFirestore, FieldValue } from 'firebase-admin/firestore';

if (!process.env.GOOGLE_APPLICATION_CREDENTIALS) {
  console.error('Defina GOOGLE_APPLICATION_CREDENTIALS apontando para o JSON da service account.');
  process.exit(1);
}

const execute = process.argv.includes('--yes');
const seed = JSON.parse(readFileSync(new URL('./seed.v2.json', import.meta.url), 'utf8'));

initializeApp({ credential: applicationDefault() });
const db = getFirestore();

const existing = await db.collection('criticals').get();
console.log(`Hoje no Firestore: ${existing.size} críticos (serão apagados).`);
console.log(`Do seed.v2.json:   ${seed.criticals.length} críticos (serão gravados).`);

if (!execute) {
  console.log('\nSimulação. Nada foi alterado. Use --yes para executar.');
  process.exit(0);
}

// Batches de até 400 operações (limite do Firestore: 500).
async function commitInChunks(ops) {
  for (let i = 0; i < ops.length; i += 400) {
    const batch = db.batch();
    ops.slice(i, i + 400).forEach((op) => op(batch));
    await batch.commit();
  }
}

await commitInChunks(existing.docs.map((d) => (b) => b.delete(d.ref)));
console.log('Documentos antigos apagados.');

await commitInChunks(
  seed.criticals.map(({ id, migratedFrom, ...data }) => (b) =>
    b.set(db.collection('criticals').doc(id), {
      ...data,
      createdAt: FieldValue.serverTimestamp(),
      updatedAt: FieldValue.serverTimestamp(),
    }),
  ),
);
console.log(`Gravados ${seed.criticals.length} críticos no modelo v2.`);
