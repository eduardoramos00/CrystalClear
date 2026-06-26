# Crystal Clear — Portal de Transparência

> Plataforma para a gestão e consulta de **declarações de interesses** de agentes políticos,
> promovendo a transparência na vida pública.

**Crystal Clear** é uma aplicação Java desenvolvida ao longo do 2.º semestre no âmbito do
**Projeto Integrador** da [Licenciatura em Engenharia Informática (LEI)](https://www.isep.ipp.pt/Course/Course/26)
do [ISEP — Instituto Superior de Engenharia do Porto](https://www.isep.ipp.pt).

O sistema permite que **agentes políticos** submetam as suas declarações de interesses, que o
**Comité de Ética** as valide, e que **jornalistas** e **cidadãos** as consultem e submetam
queixas — com notificações por email nos momentos-chave do processo.

<p align="center">
  <img src="docs/user-manual/screenshots/00-login.png" alt="Ecrã de início de sessão do Crystal Clear" width="640">
</p>

---

## ✨ Funcionalidades principais

- **Gestão de utilizadores e acessos** — pedido de registo na plataforma, revisão e
  aprovação/rejeição de pedidos pendentes, e autenticação por perfil
  (Administrador, Agente Político, Comité de Ética, Jornalista, Cidadão).
- **Registo de entidades** — instituições (câmaras, juntas, parlamento…) e funções políticas.
- **Declarações de interesses** — submissão de declarações (com posições profissionais,
  rendimentos, património, participações empresariais e agregado familiar), importação de
  itens de declarações anteriores e **validação** pelo Comité de Ética com comentários.
- **Consulta e fiscalização** — consulta da situação integrada de um agente, da evolução dos
  seus rendimentos, do seu património imobiliário, e listagem de instituições registadas.
- **Queixas** — submissão de queixas sobre agentes políticos, avaliação (válida/inválida)
  pelo Comité de Ética e consulta pública (apenas leitura).
- **Exportação de dados** — exportação de *datasets* de declarações, de património e da
  rede familiar (entidades e relações) para **CSV**.
- **Notificações por email** — emails HTML automáticos (aprovação/rejeição de registo,
  validação/rejeição de declaração, avaliação de queixa) via SMTP do Gmail.
- **Persistência** — o estado da aplicação é guardado e recarregado automaticamente entre
  execuções.

A aplicação disponibiliza **duas interfaces**: uma **interface gráfica (JavaFX)** e uma
**interface de consola** alternativa, ambas sobre a mesma lógica de negócio.

---

## 🛠️ Tecnologias

| Categoria | Tecnologia |
|-----------|------------|
| Linguagem | **Java 17** |
| Build | **Maven** |
| Interface gráfica | **JavaFX 21** (FXML + CSS) |
| Email | **Jakarta Mail 2.0.1** (SMTP) |
| Autenticação | **AuthLib** (biblioteca académica ISEP) |
| Utilitários | Apache Commons Lang 3 |
| Testes | **JUnit 5** |
| Cobertura | **JaCoCo** |

---

## ✅ Pré-requisitos

- **JDK 17** ou superior
- **Maven 3.8+**
- Ligação à Internet na primeira execução (para descarregar dependências, incluindo a
  AuthLib alojada no repositório Repsy configurado no `pom.xml`)

---

## 🚀 Instalação e execução

### 1. Clonar o repositório

```bash
git clone <url-do-repositorio>
cd projeto-java
```

### 2. (Opcional) Configurar o envio de emails

O envio real de emails é **opcional**: sem configuração, as notificações são *simuladas* na
consola e a aplicação funciona normalmente. Para ativar o envio real, cria um ficheiro `.env`
na raiz do projeto a partir do exemplo:

```bash
cp .env.example .env
```

e preenche as [variáveis de ambiente](#-variáveis-de-ambiente).

### 3. Compilar e correr os testes

```bash
mvn clean test
```

### 4. Executar a aplicação

**Interface gráfica (JavaFX) — recomendada:**

```bash
mvn javafx:run
```

**A partir de um JAR autónomo:**

```bash
mvn clean package
java -jar target/CrystalClear-3.0-jar-with-dependencies.jar
```

**Interface de consola:** executar a classe `pt.ipp.isep.dei.Main` a partir do IDE
(IntelliJ IDEA, Eclipse, …). A interface gráfica corresponde à classe
`pt.ipp.isep.dei.ui.gui.MainLauncher`.

---

## 🔑 Contas de demonstração

Na primeira execução, a aplicação é inicializada com dados de demonstração, incluindo as
seguintes contas:

| Perfil | Email | Password |
|--------|-------|----------|
| Administrador | `admin@this.app` | `ADM123it` |
| Agente Político | `joao.silva@gov.pt` | `JOA123sil` |
| Jornalista | `pedro@media.pt` | `PED123jor` |
| Comité de Ética | `ana@etica.pt` | `ANA123eti` |
| Cidadão | `carlos@cidadao.pt` | `CAR123car` |

> ⚠️ Estas credenciais são **apenas para demonstração**. Em qualquer utilização real, devem
> ser removidas ou alteradas (ver [Notas de segurança](#-notas-de-segurança)).

---

## 🔐 Variáveis de ambiente

Definidas no ficheiro `.env` (na raiz do projeto, **nunca versionado**):

| Variável | Descrição |
|----------|-----------|
| `GMAIL_USERNAME` | Endereço Gmail usado como remetente das notificações |
| `GMAIL_APP_PASSWORD` | *App Password* de 16 caracteres do Google (requer 2FA ativa) |

A *App Password* gera-se em <https://myaccount.google.com/apppasswords>.
O provedor de email pode ser ajustado em `src/main/resources/config/email.properties`
(`gmail` ou `dei`).

---

## 📁 Estrutura do projeto

```
projeto-java/
├── pom.xml                     # Configuração Maven (dependências, plugins, build)
├── .env.example                # Modelo das variáveis de ambiente
├── docs/                       # Documentação do projeto (ver secção abaixo)
└── src/
    ├── main/
    │   ├── java/pt/ipp/isep/dei/
    │   │   ├── domain/         # Modelo de negócio (declarações, queixas, utilizadores…)
    │   │   ├── dto/            # Objetos de transferência de dados
    │   │   ├── repository/     # Armazenamento em memória + persistência
    │   │   ├── service/        # Lógica de aplicação (inclui service/email)
    │   │   ├── controller/     # Orquestração entre UI e serviços
    │   │   ├── ui/console/     # Interface de texto
    │   │   ├── ui/gui/         # Interface gráfica JavaFX
    │   │   ├── Bootstrap.java   # Dados de demonstração iniciais
    │   │   └── Main.java        # Ponto de entrada da consola
    │   └── resources/          # FXML, CSS, CSV de localidades, configurações
    └── test/                   # Testes unitários e de integração (JUnit 5)
```

A arquitetura segue uma separação clara em camadas:
**domínio → repositório → serviço → controlador → interface**.

---

## 📚 Documentação

- **[Documentação do sistema](docs/system-documentation/README.md)** — Engenharia de
  Requisitos, Análise OO e *User Stories*.
- **[Artefactos globais](docs/system-documentation/global-artifacts/README.md)** — Modelo de
  Domínio, Glossário, Diagrama de Casos de Uso e Especificação Suplementar.
- **[Manual de utilizador](docs/user-manual/user-manual.md)**
  ([versão PDF](docs/user-manual/user-manual_g143.pdf)).
- **[Guia de autenticação](docs/auth/README.md)** — notas sobre a biblioteca de autenticação.
- **Equipa** —
  [Sprint 1](docs/team-documentation/Sprint1/TeamMembersAndTasksSprint1.md) ·
  [Sprint 2](docs/team-documentation/Sprint2/TeamMembersAndTasksSprint2.md).

### Relatórios de qualidade

```bash
mvn javadoc:javadoc      # Gerar Javadoc
mvn test jacoco:report   # Gerar relatório de cobertura (target/site/jacoco)
```

---

## 🔒 Notas de segurança

Por se tratar de um projeto académico, há aspetos a ter em conta antes de qualquer uso real:

- As **credenciais de email** são carregadas exclusivamente de um ficheiro `.env` local, que
  está excluído do controlo de versões. Nunca colocar segredos diretamente no código.
- A gestão de autenticação é delegada na **AuthLib**, que guarda as passwords de forma
  reversível (não usa *hashing* criptográfico). As **contas de demonstração** do
  `Bootstrap.java` servem apenas para testes e devem ser removidas/alteradas num cenário real.
- O conteúdo introduzido pelos utilizadores é *escapado* antes de ser incluído nos emails HTML.

---

## 📄 Contexto e licença

Projeto desenvolvido para fins **educativos** no âmbito da LEI/ISEP (grupo G143).
A reutilização do código deve respeitar o contexto académico em que foi produzido.
