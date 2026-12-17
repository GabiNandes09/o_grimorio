// Envia os dados de seed.json para o Firestore.
//
// Idempotente: usa IDs deterministicos (types/1, categories/1, criticals/c001...),
// entao rodar de novo apenas sobrescreve os mesmos documentos.
//
// Uso (na pasta firebase/seed):
//   npm install
//   $env:GOOGLE_APPLICATION_CREDENTIALS = "C:\caminho\serviceAccount.json"   # PowerShell
//   npm run upload
//
// A chave da service account NUNCA deve ser commitada.

import { readFileSync } from 'node:fs';
import { initializeApp, applicationDefault } from 'firebase-admin/app';
import { getFirestore } from 'firebase-admin/firestore';

if (!process.env.GOOGLE_APPLICATION_CREDENTIALS) {
  console.error('Defina GOOGLE_APPLICATION_CREDENTIALS apontando para o JSON da service account.');
  process.exit(1);
}

const seed = JSON.parse(readFileSync(new URL('./seed.json', import.meta.url), 'utf8'));

initializeApp({ credential: applicationDefault() });
const db = getFirestore();

async function write(collection, docs) {
  // Um batch aceita no maximo 500 operacoes.
  for (let i = 0; i < docs.length; i += 400) {
    const batch = db.batch();
    for (const { id, ...data } of docs.slice(i, i + 400)) {
      // types e categories tambem guardam o id numerico como campo (usado no app e na ordenacao)
      const payload = collection === 'criticals' ? data : { id, ...data };
      batch.set(db.collection(collection).doc(String(id)), payload);
    }
    await batch.commit();
  }
  console.log(`${collection}: ${docs.length} documentos`);
}

await write('types', seed.types);
await write('categories', seed.categories);
await write('criticals', seed.criticals);
console.log('Seed concluido.');
