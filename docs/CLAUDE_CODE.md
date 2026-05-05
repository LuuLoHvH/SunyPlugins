# Continuando o desenvolvimento com Claude Code (terminal)

Este arquivo te da contexto pronto pra colar no Claude Code local quando quiser retomar o trabalho.

---

## 1. Setup inicial do Claude Code no projeto

Na primeira vez:
```bash
cd SunyPlugins
git checkout claude/file-zip-operations-UFWsd
git pull origin claude/file-zip-operations-UFWsd
claude              # abre o Claude Code
```

Dentro do Claude Code, rode:
```
/init
```

Isso cria um `CLAUDE.md` na raiz com contexto do projeto. Quando perguntar, **diga sim** — sera usado em todas as sessoes futuras.

---

## 2. Prompts prontos para retomar

### Prompt 1 — entender o estado atual
```
Leia README.md, docs/BUILD.md e docs/SATELLITES.md.
Resuma em 5 linhas o que ja foi feito e o que falta.
```

### Prompt 2 — comecar o SunyBoard
```
Implemente o plugin SunyBoard seguindo docs/SATELLITES.md.

Requisitos:
- Estender PluginBase (NUNCA JavaPlugin)
- Scoreboard sidebar por jogador, atualizada a cada N ticks (config update-interval)
- Linhas configuraveis em config.yml com placeholders {player}, {group}, {online}, {max}, {ping}
- Comando /sboard toggle pra cada jogador esconder/mostrar
- Comando /sboard reload (permissao sunyboard.admin) pra recarregar config sem restart
- Listener de PlayerJoinEvent e PlayerQuitEvent pra criar/limpar scoreboards
- Mensagens em lang/pt_BR.yml e lang/en_US.yml
- Usar TaskUtil.repeat pro update loop
- Usar SunyAPI.getLuckPerms().getGroup(player) pra placeholder {group}
- Usar PlayerUtil.getPing(player) pra placeholder {ping}

Nao esqueca de adicionar SunyBoard ao <modules> do parent pom.xml.

Compile com `mvn -pl SunyBoard -am clean package` ao terminar e me mostre o output.
```

### Prompt 3 — comecar o SunyClear
```
Implemente o plugin SunyClear seguindo docs/SATELLITES.md.

Requisitos:
- Task agendada a cada X minutos (config interval-minutes, default 10)
- Avisos com countdown: 60s, 30s, 10s, 5..1 antes do clear
- Avisos via title + actionbar + chat (configurable)
- Ao limpar: remover entidades Item de todos os mundos exceto se estiverem na whitelist (config materiais)
- Comando /sclear now (permissao sunyclear.admin) pra forcar
- Comando /sclear reload pra recarregar
- Mensagens em lang/pt_BR.yml e lang/en_US.yml
- Cancelar a task no onPluginDisable

Compile e me mostre o resultado.
```

### Prompt 4 — testar a SunyAPI sozinha primeiro
```
Antes de implementar satelites, valide que a SunyAPI compila e carrega
em um servidor Mohist 1.20.1 local.

Passos:
1. mvn -pl SunyAPI -am clean package
2. Se compilou, me ajude a configurar um servidor de teste local em ~/test-server
   (download Mohist 1.20.1, aceitar EULA, primeiro start, parar, copiar SunyAPI.jar)
3. Inicie o servidor e me mostre os logs ate "SunyAPI pronta."
4. Me mostre o conteudo de plugins/SunyAPI/config.yml gerado.
```

---

## 3. Convencoes que o Claude DEVE seguir

Cole isso no `CLAUDE.md` (ou peça pro Claude criar):

```markdown
# Convencoes do projeto SunyPlugins

## Codigo
- Pacote raiz: `dev.suny.<modulo>` (ex: `dev.suny.board`, `dev.suny.tags`)
- Plugins satelites SEMPRE estendem `dev.suny.api.core.PluginBase`, NUNCA `JavaPlugin`
- Logs: usar `getDebug().info/warn/error` — proibido `System.out.println`
- Mensagens ao jogador: usar `MessageUtil` (chat/actionbar/title) ou `ColorUtil.translate`
- Tasks: usar `TaskUtil` (sync/async/repeat) — nao chamar `Bukkit.getScheduler()` direto
- Hooks externos: sempre checar `isAvailable()` antes de usar
- Java 17, target 17

## Build
- Maven multi-modulo (parent na raiz)
- Spigot API 1.20.1, scope provided
- SunyAPI dependency com scope provided nos satelites
- `mvn -pl <modulo> -am clean package` pra compilar so um modulo

## Idioma
- Mensagens de log e codigo: portugues (pt_BR)
- Identificadores Java: ingles
- Lang files: pt_BR.yml (default) e en_US.yml

## Commit messages (Conventional Commits)
- feat(sunyboard): nova feature
- fix(sunyclear): bug fix
- docs(api): mudanca de docs
- refactor(api): refatoracao sem mudanca de comportamento
- build: pom, gradle, deps
- chore: tarefas auxiliares
```

---

## 4. Troubleshooting durante uso do Claude Code

### Claude Code nao acha o Maven
```bash
which mvn        # se vazio, mvn nao esta no PATH
export PATH=$PATH:/opt/maven/bin    # ajuste pro seu caminho
```

### Quero que o Claude rode comandos sem perguntar toda hora
Dentro do Claude Code, abra o menu (`/`) e procure por "permissions". Adicione:
- `Bash(mvn:*)` — permite qualquer mvn
- `Bash(git:*)` — permite git
- `Bash(java:*)` — permite executar java/JAR

Ou edite `.claude/settings.local.json` na raiz do projeto:
```json
{
  "permissions": {
    "allow": [
      "Bash(mvn:*)",
      "Bash(git:*)",
      "Bash(java:*)",
      "Bash(ls:*)",
      "Bash(find:*)",
      "Bash(cat:*)"
    ]
  }
}
```

### Quero ver o que o Claude esta fazendo em tempo real
Use `/verbose` dentro do Claude Code.

---

## 5. Workflow sugerido por sessao

1. **Pull antes de comecar:**
   ```bash
   git pull origin claude/file-zip-operations-UFWsd
   ```
2. **Abra o Claude Code:**
   ```bash
   claude
   ```
3. **Cole um dos prompts da secao 2.**
4. **Quando terminar, peca pra ele commitar e empurrar:**
   ```
   Faca commit das mudancas com mensagem Conventional Commits
   e empurre pra branch atual.
   ```
5. **Teste manualmente no servidor de testes.**

---

## 6. Limites do Claude Code

- Nao consegue iniciar servidores Minecraft em background de forma estavel — prefira startar voce mesmo num terminal separado e pedir pro Claude analisar logs.
- Nao consegue ver GUIs em jogo — descreva o que voce ve.
- Pode esquecer contexto entre sessoes — sempre comece pedindo pra ler `README.md` + `docs/`.

---

## 7. Quando pedir reset de contexto

Se a sessao do Claude Code estiver longa e ele comecar a misturar coisas:
1. Pare a sessao (Ctrl+C ou `/exit`)
2. Reabra com `claude`
3. Cole de novo um dos prompts da secao 2.

O `CLAUDE.md` da raiz e os `docs/*.md` cuidam de manter o contexto critico.
