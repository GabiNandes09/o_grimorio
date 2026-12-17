# 🧙‍♂️ O Grimório

![Kotlin](https://img.shields.io/badge/Kotlin-2.3.0-purple?style=for-the-badge&logo=kotlin)
![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android)
![Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=android)
![Status](https://img.shields.io/badge/Status-Em%20Desenvolvimento-yellow?style=for-the-badge)

> *“Todo grande mestre precisa de segredos bem guardados. O Grimório é o seu auxiliar digital para narrar o caos e a glória de cada combate.”*

## 📜 Sobre o Projeto

**O Grimório** é um aplicativo Android nativo desenvolvido para auxiliar Mestres e Jogadores de RPG de mesa (TTRPG).  
O objetivo é eliminar a pausa de consultar tabelas físicas, oferecendo de forma rápida e intuitiva descrições de **Acertos Críticos** e **Falhas Críticas**.

Os efeitos são curados manualmente com temática medieval e mágica, priorizando imersão visual e simplicidade de uso.

## ⚔️ Funcionalidades

- Seleção entre **Sucesso Crítico** e **Falha Crítica**
- Categorias de dano:
  - Cortante
  - Perfurante
  - Concussão
  - Ataque à Distância
  - Mágico
- Login com conta Google (Firebase Authentication)
- Críticos armazenados na nuvem (Cloud Firestore), com cache local do Firestore para leituras já feitas
- Interface imersiva com Jetpack Compose
- Sorteio aleatório entre os efeitos do tipo e da categoria escolhidos
- Personalização de fundo e som

## 📱 Screenshots

| Tela Inicial | Seleção de Categoria | Efeito Gerado |
|-------------|---------------------|---------------|
| ![Home](screenshots/print_tela_inicial.jpg) | ![Seleção](screenshots/print_3.jpg) | ![Resultado](screenshots/print_critico.jpg) |

## 🛠 Tech Stack & Arquitetura

- **Linguagem:** Kotlin [Kotlin](https://kotlinlang.org/)
- **UI:** Jetpack Compose [Jetpack Compose](https://developer.android.com/jetpack/compose) (UI Declarativa)
- **Arquitetura:** MVVM
- **DI:** Koin [Koin](https://insert-koin.io/)
- **Backend:** Firebase Authentication (Google, via Credential Manager) e Cloud Firestore
- **Preferências locais:** DataStore
- **Navegação:** Navigation Compose
- **Assincronismo:** Coroutines e Flow
- **Min SDK:** API 29 (Android 10)

## 🚀 Como Rodar o Projeto

### Pré-requisitos

- Android Studio atualizado
- JDK 17+
- Dispositivo ou emulador com Android 10 ou superior

### Instalação

```bash
git clone https://github.com/GabiNandes09/o_grimorio.git
```

### Configuração do Firebase

O app precisa de um projeto Firebase próprio (o `google-services.json` não é versionado).

1. No [console do Firebase](https://console.firebase.google.com), crie um projeto e adicione um app Android com o pacote `com.rogue.ogrimorio`.
2. Em **Configurações do projeto > Seus apps**, cadastre o **SHA-1** da sua keystore de debug. Para obtê-lo:
   ```bash
   ./gradlew signingReport
   ```
3. Em **Authentication > Sign-in method**, ative o provedor **Google**.
4. Em **Firestore Database**, crie o banco (modo produção).
5. Baixe o `google-services.json` **depois** de ativar o Google (ele passa a conter o client OAuth web) e coloque em `app/`.
6. Publique as regras de segurança: `firebase/firestore.rules` (leitura só para logados, escrita bloqueada para clientes).

### Carga inicial dos críticos

Os 248 críticos originais estão em `firebase/seed/seed.json`. Para enviá-los ao Firestore:

1. No console do Firebase, em **Configurações do projeto > Contas de serviço**, gere uma chave privada (**não a commite**).
2. Na pasta `firebase/seed`:
   ```powershell
   npm install
   $env:GOOGLE_APPLICATION_CREDENTIALS = "C:\caminho\serviceAccount.json"
   npm run upload
   ```

O script usa IDs fixos, então pode ser executado de novo sem duplicar documentos.

### Painel web

O conteúdo é gerenciado por um painel web, em repositório próprio: [O_Grimorio_web](https://github.com/GabiNandes09/O_Grimorio_web). O app apenas lê.

### Estrutura no Firestore

| Coleção | Documento | Campos |
|---|---|---|
| `types` | `1`, `2` | `id`, `name` (Acerto, Erro) |
| `categories` | `1`..`5` | `id`, `name` |
| `criticals` | `c001`..`c248` | `name`, `effect`, `typeId`, `categoryId` |

## 🗺️ Roadmap e Próximos Passos

O Grimório foi concebido para escalar. O planejamento futuro visa transformar o app de uma ferramenta *offline* para uma plataforma de conteúdo comunitário e analítico.

### Curto Prazo (UX e Personalização)
* [X] **Feedback Sonoro:** Implementação de efeitos de áudio (SFX) para interações de UI e momento do sorteio ("Roll").
* [X] **Personalização de Temas:** Permitir que o usuário altere o background da aplicação (presets iniciais e upload de imagem customizada).
* [ ] **Histórico de Combate:** Log local das últimas rolagens efetuadas para consulta rápida.

### Médio Prazo (Gerenciamento de Dados & Analytics)
* [ ] **Editor de Conteúdo (CRUD):** Interface para o usuário Adicionar, Editar e Remover seus próprios efeitos e categorias localmente.
* [ ] **Dashboard de Estatísticas:** Visualização de métricas de uso, incluindo contagem total de Acertos vs. Falhas, frequência de uso por categorias e ranking dos efeitos mais sorteados.
* [ ] **Compartilhamento:** Funcionalidade para exportar o resultado do crítico como imagem ou texto para outros apps (Discord/WhatsApp).

### Longo Prazo (Cloud & Comunidade)
* [X] **Autenticação de Usuário:** Login com Google (Firebase Authentication).
* [X] **Críticos na nuvem:** Conteúdo servido pelo Cloud Firestore.
* [ ] **Cloud Sync:** Salvar customizações do usuário (fundo, som, efeitos próprios) na nuvem.
* [ ] **Sistema de Contribuição:** Usuários poderão enviar seus efeitos criados para uma fila de auditoria. Após aprovação, esses efeitos tornam-se "Registros Padrão" para toda a base de usuários.

## 📝 Licença

Projeto proprietário para fins de portfólio e uso pessoal.  
Todos os direitos reservados.

Desenvolvido com Kotlin.
