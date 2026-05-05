# Adicionando um plugin satelite

Guia para criar um novo plugin do ecossistema SunyPlugins (ex: SunyBoard, SunyTags, SunyClear, SunyEssentials).

Todo satelite **DEVE**:
- Estender `dev.suny.api.core.PluginBase` (nao `JavaPlugin`).
- Declarar `SunyAPI` em `depend:` do `plugin.yml`.
- Usar `SunyAPI.debug()` ao inves de `System.out.println`.
- Passar mensagens por `MessageUtil` ou `ColorUtil` (cuida de cores e versoes).

---

## 1. Estrutura de pastas

Crie no nivel do repo (ao lado de `SunyAPI/`):

```
SunyBoard/
├── pom.xml
└── src/main/
    ├── java/dev/suny/board/
    │   └── SunyBoard.java
    └── resources/
        ├── plugin.yml
        ├── config.yml
        └── lang/
            ├── pt_BR.yml
            └── en_US.yml
```

---

## 2. Registrar no parent `pom.xml`

Edite `pom.xml` na raiz e descomente / adicione:

```xml
<modules>
    <module>SunyAPI</module>
    <module>SunyBoard</module>     <!-- novo -->
</modules>
```

---

## 3. `pom.xml` do satelite

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>dev.suny</groupId>
        <artifactId>sunyplugins-parent</artifactId>
        <version>1.0.0</version>
        <relativePath>../pom.xml</relativePath>
    </parent>

    <artifactId>SunyBoard</artifactId>
    <name>SunyBoard</name>

    <dependencies>
        <dependency>
            <groupId>org.spigotmc</groupId>
            <artifactId>spigot-api</artifactId>
        </dependency>
        <dependency>
            <groupId>dev.suny</groupId>
            <artifactId>SunyAPI</artifactId>
            <version>${project.version}</version>
            <scope>provided</scope>
        </dependency>
    </dependencies>
</project>
```

> `scope=provided` no SunyAPI porque ele estara como JAR separado em `plugins/` no servidor — nao queremos duplicar classes.

---

## 4. `plugin.yml` do satelite

```yaml
name: SunyBoard
version: '1.0.0'
main: dev.suny.board.SunyBoard
author: SunyPlugins
description: Scoreboard e tablist dinamicos para SMP.
api-version: '1.13'
depend:
  - SunyAPI
softdepend:
  - PlaceholderAPI
commands:
  sboard:
    description: Comandos do SunyBoard
    usage: /sboard <reload|toggle>
    permission: sunyboard.use
permissions:
  sunyboard.use:
    default: true
  sunyboard.admin:
    default: op
```

---

## 5. Classe principal — template

```java
package dev.suny.board;

import dev.suny.api.core.PluginBase;

public class SunyBoard extends PluginBase {

    private static SunyBoard instance;

    @Override
    public void onPluginEnable() {
        instance = this;

        // getConfigManager() ja foi inicializado pelo PluginBase
        // se voce tem config.yml em resources/.

        // getLang() tambem foi, se voce tem lang/pt_BR.yml ou lang/en_US.yml.

        getDebug().info("SunyBoard carregando scoreboards...");

        // 1. Carregar scoreboards do config
        // 2. Registrar listeners
        // 3. Registrar comandos
    }

    @Override
    public void onPluginDisable() {
        // Limpe tasks (TaskUtil.cancelAll(this)) e listeners
        instance = null;
    }

    public static SunyBoard getInstance() {
        return instance;
    }
}
```

---

## 6. `config.yml` minimo

```yaml
# Tempo entre atualizacoes da scoreboard (em ticks; 20 = 1s)
update-interval: 20

# Habilitar scoreboard quando o jogador entra
auto-enable: true

scoreboard:
  titulo: "&b&lSUNY &7| &fSMP"
  linhas:
    - "&8&m-----------------"
    - "&7Jogador: &f{player}"
    - "&7Grupo: &f{group}"
    - "&7Online: &f{online}/{max}"
    - "&7Ping: &f{ping}ms"
    - "&8&m-----------------"
    - "&bplay.suny.com"
```

---

## 7. APIs uteis ja disponiveis no SunyAPI

| Tarefa                       | Use                                                                |
|------------------------------|--------------------------------------------------------------------|
| Log de debug                 | `getDebug().info("...")` / `.warn(...)` / `.error(...)`            |
| Mensagem com cor             | `MessageUtil.sendChat(player, "&aOla!", "key", "val")`             |
| Cor hex (1.16+)              | `ColorUtil.translate("<#FF8800>texto")`                            |
| Title                        | `MessageUtil.sendTitle(p, t, s, fadeIn, stay, fadeOut)`            |
| Action bar                   | `MessageUtil.sendActionBar(p, "...")`                              |
| Item com nome/lore           | `ItemUtil.create(Material.DIAMOND, "&bDiamond", "&7lore")`         |
| Task sync/async              | `TaskUtil.sync(this, () -> ...)` / `TaskUtil.async(...)`           |
| Task repetida                | `TaskUtil.repeat(this, run, 0L, 20L)`                              |
| Check de versao              | `VersionHelper.isAtLeast(ServerVersion.V1_16)`                     |
| Ping cross-version           | `PlayerUtil.getPing(player)`                                       |
| Vault economy                | `SunyAPI.getVault().getBalance(player)`                            |
| LuckPerms grupo              | `SunyAPI.getLuckPerms().getGroup(player)`                          |
| Texto do lang.yml            | `getLang().get("scoreboard.titulo", "player", p.getName())`        |

---

## 8. Roadmap dos satelites

### SunyBoard (sugestao por onde comecar — mais simples)
- Scoreboard por jogador (Bukkit.getScoreboardManager().getNewScoreboard())
- Update task em `TaskUtil.repeat` (intervalo do config)
- Toggle por jogador via `/sboard toggle`
- Tablist dinamico via `Player#setPlayerListHeaderFooter` (1.13+)

### SunyClear
- Task agendada (`TaskUtil.repeat`) com countdown via title/actionbar
- `Bukkit.getWorlds().forEach(w -> w.getEntitiesByClass(Item.class).forEach(Entity::remove))`
- Whitelist de itens (config) usando `Material.valueOf`

### SunyTags
- GUI de inventory (`Bukkit.createInventory`) com itens montados via `ItemUtil.create`
- Listener de `InventoryClickEvent`
- Persistencia em arquivo (config) ou MySQL (futuro)
- Aplicar tag via prefix do LuckPerms (`SunyAPI.getLuckPerms().getApi().getUserManager()....`)

### SunyEssentials (mais complexo — deixe pro fim)
- TPA: pedidos com expiracao, GUI opcional
- Homes: limite por permissao (`sunyessentials.homes.<n>`)
- Warps: `/setwarp` so com permissao admin
- Anti-conflito Mohist: detectar mods de teleport (Forge) e warns

---

## 9. Checklist antes de commitar um satelite novo

- [ ] `pom.xml` adicionado ao parent
- [ ] `plugin.yml` com `depend: [SunyAPI]`
- [ ] Classe principal estende `PluginBase`
- [ ] Sem `System.out.println` — tudo via `getDebug()`
- [ ] Comandos registrados em `plugin.yml`
- [ ] `lang/pt_BR.yml` + `lang/en_US.yml` para todas as mensagens
- [ ] `mvn clean package` passa sem warnings
- [ ] Teste em servidor Mohist 1.20.1 local

---

## 10. Commit padrao (Conventional Commits)

```bash
git commit -m "feat(sunyboard): scoreboard inicial com config.yml e toggle"
git commit -m "fix(sunyclear): cancelar task no onDisable para evitar leak"
git commit -m "docs(satellites): adicionar exemplo de tablist no SunyBoard"
```
