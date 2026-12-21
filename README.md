![guess-market — prediction market engine](https://raw.githubusercontent.com/konstantinsartinin/guess-market/master/docs/hero.svg)

A full-stack prediction market built in plain Java 25 (no Maven or Gradle—compiled directly with `javac` via `tools/build.sh`). It supports **two trading mechanisms** (LMSR automated market maker and a price-time limit order book), an atomic account **ledger**, event **settlement**, **XML/XSD catalog loading (v1–v3)**, a **Tomcat 10.1 servlet API** with shared chat, and **three clients**: console, JavaFX desktop (standalone or networked), and React/TypeScript web.

## Architecture

The codebase splits cleanly into eight modules. `ui-fx` depends only on `api`, so the exact same JavaFX UI runs both locally (`ui-desktop`) and over HTTP against Tomcat (`ui-client`).

![guess-market module dependency graph](https://raw.githubusercontent.com/konstantinsartinin/guess-market/master/docs/architecture.svg)

## Pricing Mechanics

Every event selects one of two pluggable `TradingMechanism` implementations:

![LMSR softmax price curve vs Order Book depth ladder](https://raw.githubusercontent.com/konstantinsartinin/guess-market/master/docs/pricing.svg)

## Event Lifecycle &amp; Trade Flow

![Event lifecycle and trade pipeline](https://raw.githubusercontent.com/konstantinsartinin/guess-market/master/docs/lifecycle.svg)

## Desktop &amp; Web UI Skins

`ui-fx` ships three complete CSS skins (`theme.css`) paired with bundled Nerd Fonts, custom probability charts, sparklines, an equalizer indicator, and a shared chat drawer:

![Three built-in UI skins: Rosé Pine Dawn, Catppuccin Mocha, Gruvbox Dark](https://raw.githubusercontent.com/konstantinsartinin/guess-market/master/docs/skins.svg)

## Modules

| Module | Src Files | Role |
|---|---:|---|
| `api` | 25 | Context interfaces, DTOs, enums (`EventStatus`, `MechanismType`, `CommissionTiming`) |
| `service` | 88 | Domain model, `LmsrTradingMechanism`, `OrderBookTradingMechanism`, matching, risk, ledger, settlement, MapStruct mapper, XML/XSD loaders (v1–v3) |
| `server` | 26 | Tomcat 10.1 WAR (`/guess-market`), session auth, `EngineLockFilter`, `CorsFilter`, shared `ChatRoom` |
| `ui-fx` | 70 | Shared JavaFX views, FXML controllers, custom charts/sparklines, chat drawer, 3 skins |
| `ui-client` | 9 | Networked JavaFX client talking to `server` via OkHttp |
| `ui-desktop` | 5 | Standalone JavaFX app running `service` in-process |
| `ui-console` | 13 | Terminal UI driving `service` directly |
| `ui-web` | 8 | React 18 + TypeScript + Vite browser client |

## HTTP API

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/api/health` | Liveness check |
| `POST` | `/api/login` / `/api/logout` | Session auth |
| `GET` | `/api/sync` | Full state snapshot for connected clients |
| `GET` | `/api/events`, `/api/events/{name}` | Event summaries and details (incl. order book) |
| `POST` | `/api/events/{name}/open` | Transition `DRAFT → ACTIVE` |
| `POST` | `/api/events/{name}/resolve` | Market maker settles an event (`ACTIVE → SETTLED`) |
| `POST` | `/api/orders` | Submit a `BUY` or `SELL` order |
| `POST` | `/api/upload` | Load events from XML |
| `GET` | `/api/users` | List users |
| `GET` | `/api/user/account` | Account balance, positions, and ledger entries |
| `POST` | `/api/user/deposit` | Deposit funds |
| `GET` / `POST` | `/api/chat` | Shared chat room for logged-in users |

## Quickstart

Requires **JDK 25** (and **Tomcat 10.1+** for the server; **Node.js** for `ui-web`). All Java dependencies are vendored under `lib/`.

```bash
# 1. Compile all Java modules (plain javac, dependency order)
bash tools/build.sh

# 2. Run the JUnit test suite (25 test files) + JaCoCo coverage report
bash tools/test.sh
# -> build/coverage/html/index.html

# 3. Package runnable JARs, guess-market.war, and client bundle
bash tools/package.sh

# 4. Deploy WAR and start Tomcat (set CATALINA_HOME if not under /c/tomcat/)
bash tools/tomcat.sh
# -> http://localhost:8080/guess-market/api/health
```

Run the standalone clients from `build/dist`:

```bash
cd build/dist
java -jar ui-console.jar   # CLI
java -jar ui-desktop.jar   # Standalone JavaFX
java -jar ui-client.jar    # Networked JavaFX client (connects to Tomcat)
```

Run the web client (`ui-web`):

```bash
cd ui-web
npm install
npm run dev
```

---

*Built as CS coursework (ex-1 → ex-4), evolving from an XML-loaded console engine into a multi-client prediction market with a servlet backend and browser UI.*

*By [Kostya Sartinin](https://sartin.in) · [All projects](https://sartin.in/projects/) · Canonical mirror on [git.sartin.in](https://git.sartin.in/guess-market/about/)*
