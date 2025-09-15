# Documentação Completa - Projeto TodoList

## Visão Geral do Projeto

Este é um projeto de lista de tarefas (TodoList) desenvolvido em Java utilizando a biblioteca SWT (Standard Widget Toolkit) para a interface gráfica e banco de dados H2 embarcado para persistência de dados. O projeto segue uma arquitetura em camadas (MVC + Service Layer) para melhor organização e manutenibilidade do código.

## Arquitetura do Projeto

### Padrão Arquitetural: MVC + Service Layer

```
┌─────────────┐    ┌──────────────┐    ┌─────────────┐    ┌─────────────┐
│    View     │ ──▶│ Controller   │ ──▶│   Service   │ ──▶│    Model    │
│  (TaskView) │    │(TaskController)│    │(TaskService)│    │(TaskEntity) │
└─────────────┘    └──────────────┘    └─────────────┘    └─────────────┘
                                              │
                                              ▼
                                       ┌─────────────┐
                                       │     DAO     │
                                       │  (Dao.java) │
                                       └─────────────┘
                                              │
                                              ▼
                                       ┌─────────────┐
                                       │  Database   │
                                       │   (H2 DB)   │
                                       └─────────────┘
```

## Estrutura de Pacotes

```
src/main/java/com/leticia/
├── Main.java                    # Classe principal (Entry Point)
├── controller/
│   └── TaskController.java      # Controlador da aplicação
├── model/
│   └── TaskEntity.java          # Entidade/Modelo de dados
├── service/
│   ├── TaskService.java         # Regras de negócio
│   ├── DataBaseService.java     # Gerenciamento do banco
│   └── Dao.java                 # Acesso aos dados
└── view/
    └── TaskView.java            # Interface gráfica (SWT)
```

## Descrição Detalhada das Classes

### 1. Main.java - Ponto de Entrada
**Responsabilidade**: Inicializar a aplicação e configurar as dependências principais.

```java
public class Main {
    public static void main(String[] args) {
        TaskController controller = new TaskController();
        TaskView view = new TaskView(controller);
        controller.setView(view);
        view.run();
    }
}
```

**Características**:
- Cria o `TaskController`
- Cria a `TaskView` e injeta o controller
- Estabelece a comunicação bidirecional entre View e Controller
- Inicia o loop principal da aplicação SWT
- Implementa tratamento de erros global

---

### 2. TaskEntity.java - Modelo de Dados
**Responsabilidade**: Representar a entidade "Tarefa" no sistema.

```java
public class TaskEntity {
    private int id;        // Identificador único
    private String name;   // Nome/descrição da tarefa
    private boolean done;  // Status (concluída ou pendente)
}
```

**Características**:
- **POJO** (Plain Old Java Object) simples
- Implementa `equals()` e `hashCode()` para comparações
- Implementa `toString()` para debug
- Apenas getters/setters - **sem lógica de negócio**
- Representa fielmente a estrutura da tabela no banco

---

### 3. TaskView.java - Interface Gráfica
**Responsabilidade**: Gerenciar toda a interface gráfica usando SWT.

**Principais Componentes**:
```java
- Shell (janela principal),
- Table (lista de tarefas),
- Text (campo de entrada),
- Button (botões de ação),
- MessageBox (diálogos),
```

**Funcionalidades**:
- ✅ **Adicionar tarefas**: Campo de texto + botão/Enter
- ✅ **Visualizar tarefas**: Tabela com ID, Nome e Status
- ✅ **Editar tarefas**: Duplo-click ou botão editar
- ✅ **Marcar como concluída**: Duplo-click ou botão toggle
- ✅ **Deletar tarefas**: Botão deletar com confirmação
- ✅ **Feedback visual**: Mensagens de sucesso/erro

**Padrões Utilizados**:
- **Observer Pattern**: Eventos SWT (`SelectionAdapter`)
- **Template Method**: Métodos para criação de UI (`createInputArea()`, `createTable()`)

---

### 4. TaskController.java - Controlador
**Responsabilidade**: Coordenar a comunicação entre View e Service.

**Principais Métodos**:
```java
- startApplication()     # Inicializa a aplicação
- addTask()             # Adiciona nova tarefa
- editTask()            # Edita tarefa existente  
- deleteTask()          # Remove tarefa
- toggleTaskStatus()    # Alterna status da tarefa
- refreshTaskList()     # Atualiza a lista na view
```

**Características**:
- **Não contém lógica de negócio** - delega para TaskService
- **Gerencia exceções** e traduz para mensagens de usuário
- **Coordena atualizações** da interface após operações
- **Valida entrada básica** (campos vazios)

---

### 5. TaskService.java - Regras de Negócio
**Responsabilidade**: Implementar todas as regras de negócio da aplicação.

**Principais Funcionalidades**:
```java
- createTask()          # Criação com validações
- updateTaskName()      # Atualização com validações
- deleteTask()          # Remoção com verificações
- toggleTaskStatus()    # Mudança de status
- getAllTasks()         # Buscar todas as tarefas
- getTasksByStatus()    # Filtrar por status
- getTaskStatistics()   # Estatísticas gerais
```

**Regras de Negócio Implementadas**:
- ✅ Nome da tarefa não pode estar vazio
- ✅ Nome deve ter pelo menos 3 caracteres
- ✅ Tarefa deve existir antes de ser modificada
- ✅ Log de operações importantes
- ✅ Validações de entrada

**Dependências**:
- `Dao`: Para acesso aos dados
- `DataBaseService`: Para gerenciamento do banco
- `Logger`: Para logging de operações

---

### 6. Dao.java - Acesso aos Dados
**Responsabilidade**: Executar operações CRUD no banco de dados.

**Operações Disponíveis**:
```java
- insert(TaskEntity)    # Inserir nova tarefa
- update(TaskEntity)    # Atualizar tarefa existente
- delete(int id)        # Deletar por ID
- findById(int id)      # Buscar por ID
- findAll()             # Buscar todas
- findByStatus(boolean) # Buscar por status
```

**Características**:
- Utiliza **PreparedStatement** para segurança
- **Controle de transações** automático
- **Mapeamento objeto-relacional** manual
- Tratamento adequado de **recursos** (try-with-resources)

---

### 7. DataBaseService.java - Gerenciamento do Banco
**Responsabilidade**: Configurar e gerenciar conexões com o banco H2.

**Funcionalidades**:
- ✅ **Singleton Pattern** - uma única instância
- ✅ **Criação automática** de tabelas
- ✅ **Gerenciamento de conexões**
- ✅ **Configuração H2** otimizada
- ✅ **Scripts de inicialização**

## Por que Duas Dependências SWT?

### O Problema: SWT é Específico por Plataforma

O SWT (Standard Widget Toolkit) é diferente do Swing porque utiliza **componentes nativos** do sistema operacional:

```java
// Windows: Usa User32.dll, GDI32.dll
// Linux: Usa GTK+ libraries  
// macOS: Usa Cocoa frameworks
```

### Solução: Profiles Maven por Plataforma

```xml
<profiles>
    <!-- Windows 64-bit -->
    <profile>
        <id>windows</id>
        <activation>
            <os>
                <family>windows</family>
                <arch>amd64</arch>
            </os>
        </activation>
        <dependencies>
            <dependency>
                <groupId>org.eclipse.swt</groupId>
                <artifactId>org.eclipse.swt.win32.win32.x86_64</artifactId>
                <version>4.3</version>
            </dependency>
        </dependencies>
    </profile>

    <!-- Linux 64-bit -->
    <profile>
        <id>linux</id>
        <dependencies>
            <dependency>
                <groupId>org.eclipse.swt</groupId>
                <artifactId>org.eclipse.swt.gtk.linux.x86_64</artifactId>
                <version>4.3</version>
            </dependency>
        </dependencies>
    </profile>
</profiles>
```

### Vantagens do SWT:
- ✅ **Performance superior** - usa widgets nativos
- ✅ **Aparência nativa** - integra com o OS
- ✅ **Menor consumo de memória**
- ✅ **Melhor responsividade**

### Desvantagens:
- ❌ **Dependência específica por plataforma**
- ❌ **JAR diferente para cada OS**
- ❌ **Distribuição mais complexa**

## Configuração do Maven

### Build Profiles
```bash
# Para Windows
mvn clean package -P windows

# Para Linux  
mvn clean package -P linux

# Automático (detecta SO)
mvn clean package
```

### Plugins Importantes

#### 1. Maven Shade Plugin - JAR Fat
```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-shade-plugin</artifactId>
    <version>3.4.1</version>
</plugin>
```
**Função**: Criar JAR executável com todas as dependências embutidas.

#### 2. Maven JAR Plugin - Manifest
```xml
<configuration>
    <archive>
        <manifest>
            <addClasspath>true</addClasspath>
            <mainClass>com.leticia.Main</mainClass>
        </manifest>
    </archive>
</configuration>
```
**Função**: Configurar classe principal no manifest.

#### 3. Maven Surefire Plugin - Testes
```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-surefire-plugin</artifactId>
    <version>3.1.2</version>
</plugin>
```
**Função**: Executar testes unitários durante o build.

## Dependências do Projeto

### Principais Dependencies

#### 1. SWT (Interface Gráfica)
```xml
<!-- Específico por plataforma via profiles -->
<artifactId>org.eclipse.swt.win32.win32.x86_64</artifactId>
<artifactId>org.eclipse.swt.gtk.linux.x86_64</artifactId>
```

#### 2. H2 Database (Persistência)
```xml
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <version>1.4.200</version>
</dependency>
```
**Por que H2?**:
- ✅ Banco embarcado - não precisa instalar servidor
- ✅ Compatível com SQL padrão
- ✅ Excelente para desenvolvimento e testes
- ✅ Arquivo único (.db)

#### 3. Logging (SLF4J + Logback)
```xml
<dependency>
    <groupId>org.slf4j</groupId>
    <artifactId>slf4j-api</artifactId>
    <version>1.7.36</version>
</dependency>
<dependency>
    <groupId>ch.qos.logback</groupId>
    <artifactId>logback-classic</artifactId>
    <version>1.2.12</version>
</dependency>
```

#### 4. Testes (JUnit + Mockito)
```xml
<dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter</artifactId>
    <version>5.10.0</version>
    <scope>test</scope>
</dependency>
```

## Como Executar o Projeto

### 1. Compilar e Empacotar
```bash
# Windows
mvn clean package -P windows

# Linux
mvn clean package -P linux
```

### 2. Executar
```bash
# JAR Fat (recomendado)
java -jar target/TodoList-windows-x64.jar

# JAR com classpath
java -cp "target/lib/*:target/TodoList-windows-x64.jar" com.leticia.Main
```

### 3. Executar Testes
```bash
mvn test
```

## Vantagens da Arquitetura Escolhida

### 1. **Separação de Responsabilidades**
- View: Apenas interface
- Controller: Apenas coordenação  
- Service: Apenas regras de negócio
- DAO: Apenas acesso a dados
- Model: Apenas representação de dados

### 2. **Facilidade de Testes**
```java
// Cada camada pode ser testada isoladamente
@Test
void testTaskValidation() {
    TaskService service = new TaskService();
    // Testa apenas regras de negócio
}
```

### 3. **Baixo Acoplamento**
- Mudanças na View não afetam Service
- Mudanças no banco não afetam Controller
- Fácil substituição de componentes

### 4. **Alta Coesão**
- Cada classe tem uma responsabilidade clara
- Métodos relacionados ficam juntos
- Fácil de entender e manter

## Melhorias Futuras Possíveis

### 1. **Funcionalidades**
- ✨ Categorias de tarefas
- ✨ Data de vencimento
- ✨ Prioridades
- ✨ Busca e filtros avançados
- ✨ Import/Export

### 2. **Técnicas**
- 🔧 Dependency Injection (Spring/CDI)
- 🔧 Repository Pattern
- 🔧 Event-Driven Architecture
- 🔧 Validation Framework (Bean Validation)
- 🔧 Migration para JavaFX ou Swing

### 3. **Infraestrutura**
- 🏗️ Docker Container
- 🏗️ CI/CD Pipeline
- 🏗️ Executável nativo (GraalVM)
- 🏗️ Instalador multiplataforma

## Conclusão

Este projeto demonstra uma implementação sólida de uma aplicação desktop Java seguindo boas práticas de arquitetura de software. A escolha do SWT proporciona uma interface nativa e performática, enquanto a separação em camadas garante manutenibilidade e extensibilidade do código.

A utilização de profiles Maven resolve elegantemente o problema da dependência específica por plataforma do SWT, permitindo builds automatizados para diferentes sistemas operacionais.