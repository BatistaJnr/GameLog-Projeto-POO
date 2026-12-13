# 🎮 GameLog

Aplicação web full-stack desenvolvida para a disciplina de **Programação Orientada a Objetos (POO)**, inspirada no Letterboxd e voltada para catalogação pessoal de jogos, controle de backlog, registro de sessões e análises.

![Java](https://img.shields.io/badge/Java-21+-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.x-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![H2 Database](https://img.shields.io/badge/H2-Database-004088?style=for-the-badge)
![JavaScript](https://img.shields.io/badge/JavaScript-ES2023-F7DF1E?style=for-the-badge&logo=javascript&logoColor=black)

---

## ✨ Funcionalidades

- **Perfil Gamer Personalizável:** Edição de nome de exibição, tag, biografia e upload de foto de perfil (armazenada localmente em `./data/uploads/`) ou uso de emoji/URL externa.
- **Vitrine de Favoritos:** Seleção de até 4 jogos favoritos diretamente no modal de detalhes (`☆ Favoritar`) para destaque no perfil.
- **Catálogo Local & Integração IGDB:** Cadastro manual de jogos ou busca e importação direta via API da **IGDB (Twitch)**.
- **Registro Unificado (`+ LOG`):** Modal centralizado que permite atualizar simultaneamente o status no backlog, publicar uma análise com nota (1 a 5 estrelas + recomendado) e registrar sessões de jogo com horas jogadas.
- **Backlog Inteligente:** Filtros por status (*Quero Jogar*, *Jogando*, *Em Pausa*, *Zerado*, *Abandonado*), alternância entre visualização em **Lista Detalhada** e **Capas Grandes**, além de modal completo com histórico de sessões e tempo total acumulado.
- **Listas Personalizadas & Estatísticas:** Criação de coleções temáticas, diário cronológico de atividades, histograma de notas com média geral e alternância entre **Tema Escuro e Claro**.

---

## 🧱 Conceitos de POO Aplicados

O backend foi estruturado aplicando os pilares e boas práticas da Programação Orientada a Objetos em Java:

- **Classes e Objetos:** Modelagem das entidades do domínio (`Game`, `UserProfile`, `BacklogItem`, `Review`, `GameList`, `DiaryEntry`) representando os elementos reais do sistema.
- **Encapsulamento:** Atributos privados (`private`) nas entidades JPA, controlados por métodos de acesso e regras de validação via *Bean Validation* (`@NotBlank`, `@Size`).
- **Composição e Associação:** Relacionamentos entre entidades (`@ManyToOne`, `@ManyToMany`), conectando avaliações, itens de backlog, listas e sessões aos jogos cadastrados.
- **Abstração e Herança:** Interfaces de acesso a dados (`GameRepository`, `BacklogItemRepository`, `ReviewRepository`, etc.) estendendo `JpaRepository`, abstraindo operações de persistência.
- **Polimorfismo:** Implementação e sobrescrita de métodos de interfaces do framework, como `WebConfig implements WebMvcConfigurer` (`addResourceHandlers`) para mapeamento dinâmico de arquivos estáticos de upload.
- **Imutabilidade com Records:** Uso de *Java Records* (`UpdateProfileRequest`, DTOs) para transferência segura e imutável de dados entre camadas.

---

## 🗂️ Estrutura do Projeto

```text
GameLog-Projeto-POO/
├── data/                        # Banco H2 persistente e uploads locais de avatar
├── src/main/
│   ├── java/com/gamelog/
│   │   ├── config/              # Configurações Web MVC e recursos estáticos (/uploads/**)
│   │   ├── controller/          # Controladores REST (/api/games, /api/backlog, /api/profile, etc.)
│   │   ├── domain/              # Entidades JPA e Enums (Status, Prioridade)
│   │   ├── dto/                 # Objetos de transferência de dados (Records)
│   │   ├── repository/          # Interfaces Spring Data JPA
│   │   └── service/             # Regras de negócio e integração com a API IGDB
│   └── resources/
│       ├── static/              # Frontend SPA (index.html, styles.css, app.js)
│       └── application.properties
└── pom.xml
```

---

## 🚀 Como Executar Localmente

### Pré-requisitos
- **Java JDK 21** (ou superior) instalado e configurado no `PATH`
- **Maven** (ou utilize o Maven Wrapper incluído no projeto)

### Passo a passo

1. **Clone o repositório:**
   ```bash
   git clone [https://github.com/BatistaJnr/GameLog-Projeto-POO.git](https://github.com/BatistaJnr/GameLog-Projeto-POO.git)
   cd GameLog-Projeto-POO
   ```

2. **Execute a aplicação:**
   - **Windows (PowerShell / CMD):**
     ```powershell
     .\mvnw.cmd spring-boot:run
     ```
   - **Linux / macOS:**
     ```bash
     ./mvnw spring-boot:run
     ```

3. **Acesse no navegador:**
   ```text
   http://localhost:8080
   ```

> **Nota sobre o banco de dados:** O projeto utiliza o banco **H2** em arquivo (`./data/`), garantindo que jogos, análises, listas e a foto de perfil permaneçam salvos mesmo após reiniciar o servidor.

### 🔑 Configuração Opcional da API IGDB
Para habilitar a busca externa de jogos na IGDB, configure suas credenciais da Twitch Developer no `application.properties` ou via variáveis de ambiente:
```properties
igdb.client-id=SEU_CLIENT_ID
igdb.client-secret=SEU_CLIENT_SECRET
```
*(Sem essas chaves, o sistema opera normalmente em modo `LOCAL` com cadastro manual.)*

---

## 🔌 Principais Endpoints da API

| Método | Rota | Descrição |
| :--- | :--- | :--- |
| `GET` / `PUT` | `/api/profile` | Consulta e atualiza dados do perfil |
| `POST` | `/api/profile/avatar` | Faz upload da foto de perfil (`multipart/form-data`) |
| `GET` / `POST` | `/api/games` | Lista jogos locais ou cadastra um novo jogo |
| `GET` / `POST` | `/api/games/search` e `/import` | Busca jogos na IGDB e importa para a biblioteca |
| `GET` / `POST` / `PATCH` / `DELETE` | `/api/backlog` | Gerencia status, prioridade e notas do backlog |
| `GET` / `POST` / `PUT` / `DELETE` | `/api/reviews` | Gerencia notas e análises dos jogos |
| `GET` / `POST` | `/api/diary` e `/api/diary/sessions` | Consulta histórico e registra sessões de jogo |
| `GET` / `POST` / `DELETE` | `/api/lists` | Gerencia listas personalizadas e favoritos |

---

## 👨‍💻 Autor

Desenvolvido por **João Batista** ([@BatistaJnr](https://github.com/BatistaJnr)) — Instituto Federal da Bahia (IFBA).
