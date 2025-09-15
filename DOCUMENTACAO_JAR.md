# Documentação Completa - Arquivos JAR

## O que é um arquivo JAR?

JAR (Java Archive) é um formato de arquivo que combina muitos arquivos Java compilados (.class) e metadados em um único arquivo comprimido. É baseado no formato ZIP e é usado para distribuir aplicações e bibliotecas Java.

## Tipos de JAR

### 1. JAR Simples
- Contém apenas os arquivos .class do seu projeto
- **Não inclui dependências externas**
- Requer que todas as bibliotecas estejam no classpath

### 2. JAR Fat (Uber JAR)
- Contém os arquivos .class do seu projeto **+ todas as dependências**
- É auto-suficiente - não precisa de bibliotecas externas
- Arquivo maior, mas mais fácil de distribuir

## Manifest (MANIFEST.MF)

O arquivo manifest fica em `META-INF/MANIFEST.MF` dentro do JAR e contém metadados importantes:

```
Manifest-Version: 1.0
Main-Class: com.leticia.Main
Class-Path: lib/h2-1.4.200.jar lib/slf4j-api-1.7.36.jar
```

### Principais atributos:
- `Main-Class`: Define qual classe contém o método main()
- `Class-Path`: Lista as dependências externas (apenas para JAR simples)

## Comandos para Execução

### 1. JAR Executável (com Main-Class definido)
```bash
java -jar meu-arquivo.jar
```

### 2. Especificando a classe main manualmente
```bash
java -cp meu-arquivo.jar com.leticia.Main
```

### 3. Com dependências externas (JAR simples)
```bash
# Windows
java -cp "lib/*;meu-arquivo.jar" com.leticia.Main

# Linux/Mac
java -cp "lib/*:meu-arquivo.jar" com.leticia.Main
```

### 4. Definindo classpath adicional
```bash
java -cp "dependencias/*:configs/" -jar meu-arquivo.jar
```

## Classpath Explicado

O classpath é o caminho onde a JVM procura por arquivos .class e bibliotecas.

### Sintaxe:
- **Windows**: Use `;` para separar caminhos
- **Linux/Mac**: Use `:` para separar caminhos
- **Wildcard**: Use `*` para incluir todos os JARs de um diretório

### Exemplos:
```bash
# Múltiplas pastas
java -cp "src/main/classes:lib/*:config/" com.leticia.Main

# Apenas JARs específicos
java -cp "app.jar:lib/database.jar:lib/logging.jar" com.leticia.Main

# Diretório atual + bibliotecas
java -cp ".:lib/*" com.leticia.Main
```

### Opções de classpath:
- `-cp` ou `-classpath`: Forma completa
- Precedência: classpath da linha de comando > MANIFEST > variável CLASSPATH

## Comandos Maven para Gerar JARs

### 1. JAR Simples
```bash
mvn clean compile
mvn jar:jar
```

### 2. JAR com dependências copiadas
```bash
mvn clean package
mvn dependency:copy-dependencies
```

### 3. JAR Fat (usando shade plugin)
```bash
mvn clean package
```

### 4. Para plataformas específicas
```bash
# Linux
mvn clean package -P linux

# Windows  
mvn clean package -P windows
```

## Estrutura de Diretórios Típica

```
projeto/
├── target/
│   ├── classes/                    # Arquivos .class compilados
│   ├── lib/                       # Dependências (se copiadas)
│   ├── meu-projeto-1.0.jar        # JAR simples
│   └── meu-projeto-1.0-shaded.jar # JAR Fat
├── src/main/java/
└── pom.xml
```

## Comandos Úteis para Diagnóstico

### 1. Visualizar conteúdo do JAR
```bash
jar -tf meu-arquivo.jar
```

### 2. Extrair JAR
```bash
jar -xf meu-arquivo.jar
```

### 3. Ver o manifest
```bash
jar -xf meu-arquivo.jar META-INF/MANIFEST.MF
cat META-INF/MANIFEST.MF
```

### 4. Verificar classe main
```bash
java -jar meu-arquivo.jar --version
```

### 5. Debug de classpath
```bash
java -verbose:class -jar meu-arquivo.jar
```

## Problemas Comuns e Soluções

### 1. "Could not find or load main class"
**Causa**: Main-Class não definido no manifest ou classpath incorreto
```bash
# Solução: especificar classe manualmente
java -cp meu-arquivo.jar com.leticia.Main
```

### 2. "ClassNotFoundException" 
**Causa**: Dependência faltando no classpath
```bash
# Solução: adicionar dependências
java -cp "meu-arquivo.jar:lib/*" com.leticia.Main
```

### 3. "NoClassDefFoundError"
**Causa**: Classe encontrada em tempo de compilação mas não em tempo de execução
```bash
# Solução: verificar se todas as dependências estão no classpath
java -verbose:class -cp "complete-classpath" com.leticia.Main
```

## Configuração no seu projeto TodoList

### Seu pom.xml está configurado para gerar:

1. **JAR Simples**: `TodoMVC-linux-x64-1.0-SNAPSHOT.jar`
   ```bash
   java -cp "target/lib/*:target/TodoMVC-linux-x64-1.0-SNAPSHOT.jar" com.leticia.Main
   ```

2. **JAR Fat**: `TodoMVC-linux-x64-1.0-SNAPSHOT.jar` (com shade plugin)
   ```bash
   java -jar target/TodoMVC-linux-x64-1.0-SNAPSHOT.jar
   ```

### Para executar após build:
```bash
# 1. Gerar o JAR
mvn clean package -P linux

# 2. Executar (JAR Fat - recomendado)
java -jar target/TodoMVC-linux-x64-1.0-SNAPSHOT.jar

# 3. Ou executar especificando classpath (JAR simples)
java -cp "target/dependency/*:target/TodoMVC-linux-x64-1.0-SNAPSHOT.jar" com.leticia.Main
```

## Vantagens e Desvantagens

| Tipo | Vantagens | Desvantagens |
|------|-----------|--------------|
| **JAR Simples** | Arquivo pequeno, dependências atualizáveis separadamente | Requer instalação de dependências, classpath complexo |
| **JAR Fat** | Auto-suficiente, fácil distribuição, um só arquivo | Arquivo grande, duplicação de bibliotecas |

## Melhores Práticas

1. **Use JAR Fat para distribuição final**
2. **Use JAR simples durante desenvolvimento**
3. **Sempre defina Main-Class no manifest**
4. **Documente as dependências necessárias**
5. **Teste em ambiente limpo antes de distribuir**
6. **Use profiles Maven para diferentes plataformas**