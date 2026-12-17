// Cria o perfil (users/{uid}) de quem está no Firebase Authentication mas ainda não aparece
// na tela Usuários do painel.
//
// Isso acontece com quem entrou usando uma versão do app anterior à que grava o perfil ao
// logar. Quem já tem perfil não é alterado; os dados vêm do próprio Authentication.
//
// Uso (na pasta firebase/seed):
//   $env:GOOGLE_APPLICATION_CREDENTIALS = "C:\caminho\serviceAccount.json"
//   node sync-users.mjs          # só mostra quem seria criado
//   node sync-users.mjs --yes    # cria os perfis

import { initializeApp, applicationDefault } from 'firebase-admin/app';
import { getAuth } from 'firebase-admin/auth';
import { getFirestore, Timestamp } from 'firebase-admin/firestore';

if (!process.env.GOOGLE_APPLICATION_CREDENTIALS) {
  console.error('Defina GOOGLE_APPLICATION_CREDENTIALS apontando para o JSON da service account.');
  process.exit(1);
}

const apply = process.argv.includes('--yes');

initializeApp({ credential: applicationDefault() });
const auth = getAuth();
const db = getFirestore();

const existing = new Set((await db.collection('users').get()).docs.map((d) => d.id));

let created = 0;
let pageToken;
do {
  const page = await auth.listUsers(1000, pageToken);
  for (const u of page.users) {
    if (existing.has(u.uid) || !u.email) continue;

    const profile = {
      email: u.email,
      lastLoginAt: u.metadata.lastSignInTime ? Timestamp.fromDate(new Date(u.metadata.lastSignInTime)) : Timestamp.now(),
    };
    if (u.displayName) profile.displayName = u.displayName;
    if (u.photoURL) profile.photoURL = u.photoURL;

    console.log(`${apply ? 'criado' : 'seria criado'}: ${u.email}`);
    if (apply) await db.collection('users').doc(u.uid).set(profile);
    created += 1;
  }
  pageToken = page.pageToken;
} while (pageToken);

if (created === 0) console.log('Todos já têm perfil.');
else if (!apply) console.log('\nNada foi gravado. Rode com --yes para criar.');
