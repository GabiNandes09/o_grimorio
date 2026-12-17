// Define o papel de uma conta (documento roles/{uid} no Firestore).
//
// Uso normal: o master troca papéis pela tela "Usuários" do painel web.
// Este script serve para criar o PRIMEIRO master e para emergências, porque usa o Admin SDK
// (ignora as regras do Firestore).
//
// Uso (na pasta firebase/seed):
//   $env:GOOGLE_APPLICATION_CREDENTIALS = "C:\caminho\serviceAccount.json"
//   node set-role.mjs voce@gmail.com master
//   node set-role.mjs outra@gmail.com editor
//   node set-role.mjs alguem@gmail.com none      # remove o acesso
//   node set-role.mjs --list                     # lista quem tem papel
//
// A conta precisa ter feito login ao menos uma vez (no app ou no painel).

import { initializeApp, applicationDefault } from 'firebase-admin/app';
import { getAuth } from 'firebase-admin/auth';
import { getFirestore, FieldValue } from 'firebase-admin/firestore';

if (!process.env.GOOGLE_APPLICATION_CREDENTIALS) {
  console.error('Defina GOOGLE_APPLICATION_CREDENTIALS apontando para o JSON da service account.');
  process.exit(1);
}

initializeApp({ credential: applicationDefault() });
const auth = getAuth();
const db = getFirestore();

const [arg1, arg2] = process.argv.slice(2);

if (arg1 === '--list') {
  const snap = await db.collection('roles').get();
  const rows = snap.docs
    .map((d) => ({ uid: d.id, ...d.data() }))
    .filter((r) => r.role === 'master' || r.role === 'editor')
    .sort((a, b) => (a.role === b.role ? 0 : a.role === 'master' ? -1 : 1));
  rows.forEach((r) => console.log(`${r.role.padEnd(6)}  ${r.email}  (${r.uid})`));
  if (rows.length === 0) console.log('Ninguém tem papel.');
  process.exit(0);
}

const valid = ['master', 'editor', 'none'];
if (!arg1 || !valid.includes(arg2)) {
  console.error('Uso: node set-role.mjs <email> <master|editor|none>   |   node set-role.mjs --list');
  process.exit(1);
}

try {
  const user = await auth.getUserByEmail(arg1.trim().toLowerCase());
  await db.collection('roles').doc(user.uid).set({
    role: arg2,
    email: user.email,
    updatedAt: FieldValue.serverTimestamp(),
    updatedBy: { uid: 'script', email: null, displayName: 'set-role.mjs' },
  });
  // Limpa claims antigos (versão anterior guardava o papel no token).
  if (user.customClaims && (user.customClaims.admin || user.customClaims.master)) {
    await auth.setCustomUserClaims(user.uid, null);
  }
  console.log(`${user.email} agora é: ${arg2}`);
} catch (e) {
  if (e.code === 'auth/user-not-found') {
    console.error('Conta não encontrada. A pessoa precisa entrar ao menos uma vez (no app ou no painel) antes.');
  } else {
    console.error(e);
  }
  process.exit(1);
}
