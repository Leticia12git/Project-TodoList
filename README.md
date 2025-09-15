# TodoList

Uma aplicação de lista de tarefas desktop desenvolvida em Java usando SWT (Standard Widget Toolkit) e banco de dados H2.

## 📋 Sobre o Projeto

Esta é uma aplicação de gerenciamento de tarefas com interface gráfica que permite aos usuários criar, editar, marcar como concluída e excluir tarefas. A aplicação utiliza arquitetura MVC (Model-View-Controller) e persistência de dados com banco H2 embarcado.

## 🛠️ Tecnologias Utilizadas

- **Java 8+** - Linguagem de programação
- **SWT (Standard Widget Toolkit)** - Framework para interface gráfica
- **H2 Database** - Banco de dados embarcado
- **Maven** - Gerenciamento de dependências e build
- **JUnit 5** - Framework de testes
- **Mockito** - Framework para mocks em testes

## 🏗️ Arquitetura

O projeto segue o padrão **MVC (Model-View-Controller)**:

```
src/main/java/com/leticia/
├── Main.java                    # Classe principal
├── model/
│   └── TaskEntity.java         # Entidade de tarefa
├── view/
│   └── TaskView.java           # Interface gráfica (SWT)
├── controller/
│   └── TaskController.java     # Controlador
└── service/
    ├── TaskService.java        # Lógica de negócio
    ├── Dao.java               # Acesso a dados
    └── DataBaseService.java   # Conexão com BD
```

## ⚡ Funcionalidades

- ✅ Criar novas tarefas
- ✅ Marcar tarefas como concluídas/pendentes
- ✅ Editar nome das tarefas
- ✅ Excluir tarefas
- ✅ Visualizar estatísticas (total, concluídas, pendentes)
- ✅ Marcar todas as tarefas como concluídas
- ✅ Limpar tarefas concluídas
- ✅ Filtrar tarefas por status
- ✅ Persistência de dados com H2

## 🚀 Como Executar

### Pré-requisitos

- Java 8 ou superior
- Maven 3.6+

### Executando a Aplicação

1. **Clone o repositório:**
```bash
git clone <url-do-repositorio>
cd TodoList
```

2. **Compile e execute:**
```bash
# Compilar o projeto
mvn clean compile

# Executar a aplicação
mvn exec:java
```

3. **Ou execute diretamente:**
```bash
mvn clean package
java -jar target/TodoList-1.0-SNAPSHOT-shaded.jar
```

## 🧪 Executando Testes

```bash
# Executar todos os testes
mvn test

# Executar testes com relatório detalhado
mvn test -Dtest=**/*Test
```

## 📦 Build e Distribuição

O projeto está configurado para gerar diferentes tipos de artifacts:

### JAR Executável Simples
```bash
mvn clean package
# Gera: target/TodoList-1.0-SNAPSHOT.jar
```

### JAR Fat (com dependências)
```bash
mvn clean package
# Gera: target/TodoList-1.0-SNAPSHOT-shaded.jar
```

### Builds Específicos por Plataforma
```bash
# Windows
mvn clean package -P windows
# Gera: target/TodoMVC-windows-x64.jar

# Linux
mvn clean package -P linux
# Gera: target/TodoMVC-linux-x64.jar
```

## 💾 Banco de Dados

A aplicação utiliza H2 Database em modo embarcado:
- **Localização:** `~/todolist.db` (pasta do usuário)
- **Configuração:** Automática na primeira execução
- **Persistência:** Dados mantidos entre execuções

## 🎨 Interface

A interface gráfica foi desenvolvida com SWT e oferece:
- Tabela de tarefas com colunas: ID, Nome, Status
- Campo de entrada para novas tarefas
- Botões para ações (Adicionar, Editar, Excluir, etc.)
- Estatísticas em tempo real
- Filtros por status

## 🤝 Contribuindo

1. Fork o projeto
2. Crie uma branch para sua feature (`git checkout -b feature/AmazingFeature`)
3. Commit suas mudanças (`git commit -m 'Add some AmazingFeature'`)
4. Push para a branch (`git push origin feature/AmazingFeature`)
5. Abra um Pull Request

## 📝 Licença

Este projeto está sob a licença MIT. Veja o arquivo `LICENSE` para mais detalhes.

## 👤 Autor

**Letícia Silva**
- GitHub: [@leticia.silva](https://github.com/leticia.silva)

## 🐛 Problemas Conhecidos

- A aplicação requer que o SWT seja compatível com o sistema operacional
- Primeira execução pode ser mais lenta devido à inicialização do banco H2

## 📈 Futuras Melhorias

- [ ] Categorias para tarefas
- [ ] Data de vencimento
- [ ] Prioridades
- [ ] Busca/filtro por texto
- [ ] Exportar/importar dados
- [ ] Temas personalizáveis