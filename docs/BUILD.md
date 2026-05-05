# Build & Install — SunyPlugins

Guia passo-a-passo para compilar e instalar a SunyAPI (e satelites) em um servidor Mohist 1.20.1 local.

---

## 1. Pre-requisitos

| Ferramenta | Versao | Como verificar              |
|------------|--------|-----------------------------|
| **JDK**    | 17+    | `java -version`             |
| **Maven**  | 3.8+   | `mvn -v`                    |
| **Git**    | 2.x+   | `git --version`             |

> **Mohist 1.20.1 roda em Java 17.** Nao use Java 8 ou 11 — falha no startup.

### Instalando no Windows
- JDK 17: https://adoptium.net/temurin/releases/?version=17
- Maven: https://maven.apache.org/download.cgi (descompactar e adicionar `bin/` ao PATH)

### Instalando no Linux / WSL
```bash
sudo apt update
sudo apt install -y openjdk-17-jdk maven git
```

---

## 2. Clonar e entrar no projeto

```bash
git clone https://github.com/LuuLoHvH/SunyPlugins.git
cd SunyPlugins
git checkout claude/file-zip-operations-UFWsd
```

> Substituir `claude/file-zip-operations-UFWsd` pela branch principal quando o merge for feito.

---

## 3. Compilar

### Build completo (todos os modulos)
```bash
mvn clean package
```

### Build apenas da SunyAPI
```bash
mvn -pl SunyAPI -am clean package
```

### Build pulando testes (mais rapido durante dev)
```bash
mvn -DskipTests clean package
```

**Onde fica o JAR?**
- `SunyAPI/target/SunyAPI-1.0.0.jar`

Quando os satelites forem adicionados, cada um gera o seu proprio JAR em `<modulo>/target/`.

---

## 4. Resolver problemas comuns de build

### Erro: `Could not transfer artifact org.spigotmc:spigot-api`
Cause: repo Spigot as vezes retorna 403. Solucao:
```bash
mvn -U clean package          # forca re-download
```
Se persistir, use o **BuildTools** localmente:
```bash
# Em uma pasta separada (ex: ~/buildtools)
wget https://hub.spigotmc.org/jenkins/job/BuildTools/lastSuccessfulBuild/artifact/target/BuildTools.jar
java -jar BuildTools.jar --rev 1.20.1
# Isso instala spigot-api 1.20.1 no seu .m2 local.
```

### Erro: `release version 17 not supported`
Sua JDK e mais antiga que 17. Instale o JDK 17 e configure `JAVA_HOME`:
```bash
# Linux
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
# Windows (PowerShell)
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-17.x.y"
```

### Erro: `Failed to read artifact descriptor for com.github.MilkBowl:VaultAPI`
O Vault esta no JitPack. Verifique se voce tem internet e se o `pom.xml` raiz tem a entrada `jitpack.io` em `<repositories>` (ja esta, so checar).

---

## 5. Instalar no servidor Mohist

1. Pare o servidor Mohist 1.20.1.
2. Copie `SunyAPI/target/SunyAPI-1.0.0.jar` para `<servidor>/plugins/`.
3. (Opcional) Copie `Vault.jar` e `LuckPerms.jar` para `plugins/` tambem se quiser as integracoes.
4. Inicie o servidor.
5. Verifique no console:
   ```
   [INFO] [SunyAPI] [SunyAPI] SunyAPI v1.0.0 habilitando...
   [INFO] [SunyAPI] [SunyAPI] Versao do servidor detectada: V1_20 (1.20.1-R0.1-SNAPSHOT)
   [INFO] [SunyAPI] [SunyAPI] SunyAPI pronta.
   ```

### Configuracao gerada
Apos primeiro start, sera criada a pasta `plugins/SunyAPI/`:
```
plugins/SunyAPI/
├── config.yml
└── lang/
    ├── pt_BR.yml
    └── en_US.yml
```

Edite `config.yml` para mudar idioma global ou nivel de debug.

---

## 6. Reload em desenvolvimento

A SunyAPI **nao implementa reload completo** ainda (so a base nos satelites). Para aplicar mudancas:
1. Pare o servidor (`stop`)
2. Recompile (`mvn clean package`)
3. Substitua o JAR em `plugins/`
4. Inicie de novo

> **Nao use `/reload`** em servidor de producao — quebra hooks com Vault/LuckPerms.

---

## 7. Validar uma instalacao funcional

Sem nenhum satelite ainda, a SunyAPI por si so nao expoe comandos. Para validar:

1. Cheque o console — deve aparecer `SunyAPI pronta.`
2. Rode `/plugins` no chat — deve listar `SunyAPI` em verde.
3. Se Vault/LuckPerms instalados, deve aparecer no log:
   ```
   Vault: integrado (Economy=true, Permissions=true)
   LuckPerms: integrado.
   ```

---

## 8. Build profile sugerido (opcional)

Para build mais rapido durante iteracao, adicione ao seu `~/.m2/settings.xml`:

```xml
<settings>
  <profiles>
    <profile>
      <id>suny-dev</id>
      <properties>
        <maven.test.skip>true</maven.test.skip>
        <maven.javadoc.skip>true</maven.javadoc.skip>
      </properties>
    </profile>
  </profiles>
  <activeProfiles>
    <activeProfile>suny-dev</activeProfile>
  </activeProfiles>
</settings>
```

---

## 9. Proximos passos

Ver [`docs/SATELLITES.md`](SATELLITES.md) para implementar SunyBoard, SunyTags, SunyClear e SunyEssentials.
