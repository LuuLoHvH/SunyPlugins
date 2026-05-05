# SunyPlugins

Ecossistema modular de plugins **Bukkit/Spigot** para SMP, com foco em **Mohist 1.20.1** (Forge + Bukkit híbrido) e compatibilidade multi-versão de **1.8 até a latest**.

O projeto é dividido em um core compartilhado (`SunyAPI`) + plugins satélites que dependem dele.

---

## Componentes do ecossistema

| Plugin           | Função                                                                 | Status           |
|------------------|------------------------------------------------------------------------|------------------|
| **SunyAPI**      | Core: configs, idioma, debug, hooks (Vault/LuckPerms), utilitários     | ✅ Implementado  |
| **SunyBoard**    | Scoreboard e tablist dinâmicos                                         | ⏳ Pendente      |
| **SunyTags**     | Sistema de tags via GUI                                                | ⏳ Pendente      |
| **SunyClear**    | Limpeza automática de drops no chão                                    | ⏳ Pendente      |
| **SunyEssentials** | TPA, homes, warps com anti-conflito de mods                          | ⏳ Pendente      |

---

## Estrutura do `dev.zip`

Os fontes da SunyAPI estão empacotados em `dev.zip` no pacote `dev.suny.api`:

```
dev/suny/api/
├── SunyAPI.java                  # Plugin principal / singleton de serviços
├── core/
│   ├── PluginBase.java           # Classe base que TODOS os plugins satélites devem estender
│   ├── ServerVersion.java        # Enum de versões (1.8 → 1.21 + UNKNOWN)
│   └── VersionHelper.java        # Detecção de versão e capabilities (hex, adventure, ping nativo)
├── config/
│   ├── ConfigManager.java        # Carregar/salvar/reload de YAML, com defaults do JAR
│   └── LangManager.java          # i18n: pt_BR / en_US, fallback automático
├── debug/
│   ├── DebugLevel.java           # OFF / BASIC / VERBOSE
│   └── DebugLogger.java          # Logger central com prefixo por plugin
├── integration/
│   ├── VaultHook.java            # Economy + Permission, null-safe
│   └── LuckPermsHook.java        # Grupos, prefix/suffix, add/remove permissões
├── message/
│   ├── ColorUtil.java            # Tradução de & e hex (<#RRGGBB> / &#RRGGBB)
│   ├── MessageUtil.java          # Chat, action bar, title, broadcast
│   └── Placeholder.java          # Placeholders internos {chave} (não substitui PlaceholderAPI)
└── util/
    ├── ItemUtil.java             # Criação de ItemStack com nome/lore/cores
    ├── PlayerUtil.java           # Cache UUID, lookup, ping cross-version (reflection)
    └── TaskUtil.java             # Wrappers do BukkitScheduler (sync/async/later/repeat)
```

**Total atual:** 16 arquivos `.java` (~40 KB).

---

## Como usar a SunyAPI nos plugins satélites

### 1. Estenda `PluginBase` em vez de `JavaPlugin`

```java
public class SunyTags extends PluginBase {
    @Override
    public void onPluginEnable() {
        getDebug().info("SunyTags carregando tags...");
        // sua lógica aqui
    }

    @Override
    public void onPluginDisable() {
        // cleanup
    }
}
```

`PluginBase` cuida automaticamente de:
- verificar se `SunyAPI` está presente (caso contrário, desabilita o plugin com mensagem clara);
- inicializar `ConfigManager` (se houver `config.yml` em `resources/`);
- inicializar `LangManager` (se houver `lang/pt_BR.yml` ou `lang/en_US.yml`);
- aplicar o nível de debug definido na SunyAPI;
- expor `reloadAll()` pra usar em `/<plugin> reload`.

### 2. Acesso a serviços globais

```java
SunyAPI.getInstance();          // instância
SunyAPI.debug();                // DebugLogger central
SunyAPI.getVault();             // VaultHook (null-safe)
SunyAPI.getLuckPerms();         // LuckPermsHook (null-safe)
```

### 3. Mensagens com cor e placeholders

```java
MessageUtil.sendChat(player, "&aOlá, {player}!", "player", player.getName());
MessageUtil.sendActionBar(player, "<#FF8800>Bem-vindo!");
MessageUtil.sendTitle(player, "&6Suny", "&7SMP", 10, 40, 10);
```

### 4. Compatibilidade multi-versão

```java
if (VersionHelper.supportsHexColor()) { /* 1.16+ */ }
if (VersionHelper.isLegacy())         { /* 1.8 - 1.12 */ }
int ping = PlayerUtil.getPing(player); // funciona de 1.8 ao latest
```

---

## Configuração da SunyAPI (`config.yml` esperado)

A SunyAPI lê as seguintes chaves do `config.yml` (todas opcionais, com defaults):

```yaml
debug: BASIC          # OFF | BASIC | VERBOSE
idioma: pt_BR         # idioma global usado por todos os plugins satélites
integracoes:
  vault: true
  luckperms: true
```

> O arquivo `config.yml` ainda **não está incluído** no `dev.zip`. A SunyAPI roda mesmo sem ele, usando os defaults acima.

---

## Documentação

| Arquivo | Conteúdo |
|---------|----------|
| [`docs/BUILD.md`](docs/BUILD.md) | Pré-requisitos, comandos `mvn`, instalação no servidor, troubleshooting |
| [`docs/SATELLITES.md`](docs/SATELLITES.md) | Como criar novos plugins satélites (template, `pom.xml`, APIs disponíveis, roadmap) |
| [`docs/CLAUDE_CODE.md`](docs/CLAUDE_CODE.md) | Prompts prontos e workflow para retomar o desenvolvimento via Claude Code no terminal |

## Próximos passos

1. ✅ ~~Adicionar `plugin.yml` e `config.yml` em `resources/`.~~
2. ✅ ~~Setup de build (Maven multi-módulo).~~
3. ✅ ~~Arquivos de idioma (`lang/pt_BR.yml`, `lang/en_US.yml`) para a SunyAPI.~~
4. ⏳ Implementar os plugins satélites (SunyBoard, SunyTags, SunyClear, SunyEssentials).
5. ⏳ Testes em servidor **Mohist 1.20.1** + verificação de fallback em 1.8.

## Build rápido

```bash
mvn clean package
# JAR em SunyAPI/target/SunyAPI-1.0.0.jar
```

Detalhes em [`docs/BUILD.md`](docs/BUILD.md).

---

## Convenções

- **Pacote raiz:** `dev.suny.<modulo>`
- **Plugins satélites SEMPRE estendem `PluginBase`**, nunca `JavaPlugin` direto.
- **Logs:** usar `getDebug()` (nunca `System.out.println`).
- **Mensagens:** sempre passar por `ColorUtil.translate` ou `MessageUtil` (cuida do hex em 1.16+ e remove em legacy).
- **Tasks:** usar `TaskUtil` em vez de `Bukkit.getScheduler()` direto.
- **Hooks externos:** todos null-safe — checar `isAvailable()` antes de funcionalidades específicas.
