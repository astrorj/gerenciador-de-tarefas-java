# Task Manager CLI + GUI + REST API

Aplicação de gerenciamento de tarefas escrita em **Java 17**, com três formas de uso:

- **Console (CLI)** — uso direto no terminal.
- **Interface gráfica (GUI)** — aplicação com janela e botões em **Swing**.
- **REST API** — API HTTP com **Spring Boot** para integração com outros sistemas.

O projeto é estruturado como um **projeto Maven profissional**, com internacionalização (i18n) em português e inglês.

## Tecnologias utilizadas

- Java 17
- Maven
- JUnit 5 (testes unitários)
- SLF4J (logging)
- Jackson (persistência em JSON)
- Swing (interface gráfica desktop)
- Spring Boot (REST API)

## Funcionalidades principais

- Criar tarefas com título, descrição e prioridade.
- Listar tarefas com **filtro opcional** por prioridade e/ou status (console e GUI).
- **Editar** título e descrição de tarefas existentes (console e GUI).
- Atualizar o status de uma tarefa (pendente, em andamento, concluída, cancelada).
- Remover tarefas.
- **Internacionalização (i18n)** — português (padrão) e inglês (use `-Dlocale=en` ao executar).
- **REST API** — endpoints REST que reutilizam o mesmo domínio e o mesmo arquivo JSON.
- Persistência das tarefas em arquivo JSON no diretório do usuário (`~/.task-manager-cli/tasks.json` no Linux/macOS ou `C:\Users\<usuario>\.task-manager-cli\tasks.json` no Windows).

## Arquitetura e organização

- `pom.xml` — configuração Maven do projeto.
- `src/main/java/com/carin/projetojava/taskmanager` — código fonte principal.
- `src/test/java/com/carin/projetojava/taskmanager` — testes unitários.

### Camada de domínio

- `Task` — entidade que representa uma tarefa (id, título, descrição, prioridade, status, datas).
- `TaskPriority` — enum de prioridades (`BAIXA`, `MEDIA`, `ALTA`, `CRITICA`).
- `TaskStatus` — enum de status (`PENDENTE`, `EM_ANDAMENTO`, `CONCLUIDA`, `CANCELADA`).

### Camada de dados

- `TaskRepository` — repositório em memória (responsável por armazenar as tarefas em uma lista).
- `TaskStorage` — persistência em arquivo JSON utilizando Jackson (carrega e salva a lista de tarefas em disco).

### Camada de serviço (regras de negócio)

- `TaskService` — centraliza as regras de criação, edição, atualização de status e remoção de tarefas.  
  Inclui validações (ex.: título obrigatório), listagem com filtro e uso do repositório.
- `Messages` — internacionalização (i18n); carrega textos de `messages_pt_BR.properties` e `messages_en.properties`.

### Interfaces de usuário

- `ConsoleUI` — interface de linha de comando:
  - Menu com: criar, listar, listar com filtro, atualizar status, editar, remover, sair.
  - Textos via `Messages` (i18n).
- `TaskManagerApplication` — classe `main` da versão console.
- `TaskManagerFrame` — janela principal da GUI:
  - Tabela de tarefas com filtros por prioridade e status (combos).
  - Botões: Adicionar, Editar, Marcar como Em andamento, Marcar como Concluída, Remover, Recarregar.
  - Textos via `Messages` (i18n).
- `TaskManagerGuiApplication` — classe `main` da versão gráfica.

### REST API (Spring Boot)

- `TaskManagerWebApplication` — classe `main` da API HTTP.
- `TaskManagerWebConfig` — configuração dos beans `TaskRepository`, `TaskService`, `TaskStorage`; carrega tarefas do JSON na subida.
- `TaskController` — REST em `/api/tasks`:
  - `GET /api/tasks` — lista tarefas (query opcional: `?priority=ALTA&status=PENDENTE`).
  - `GET /api/tasks/{id}` — busca por ID.
  - `POST /api/tasks` — cria tarefa (body JSON: titulo, descricao, prioridade).
  - `PUT /api/tasks/{id}` — edita título e descrição.
  - `PATCH /api/tasks/{id}/status` — atualiza status (body JSON: status).
  - `DELETE /api/tasks/{id}` — remove tarefa.
- DTOs: `TaskResponse`, `CreateTaskRequest`, `UpdateTaskRequest`, `UpdateStatusRequest`.

### Testes

- `TaskServiceTest` — testa as principais regras de negócio:
  - Criação de tarefa válida.
  - Validação de título obrigatório.

## Como executar

Pré-requisitos:

- Java 17+ instalado e configurado no `PATH`.
- Maven instalado.

### Dica importante sobre acentos (Windows)

Para que caracteres acentuados (como "á", "ç", "ê") apareçam corretamente no terminal do Windows, é recomendado:

- Usar o **Windows Terminal** ou PowerShell moderno;
- Antes de rodar o Maven, executar:

```bash
chcp 65001
```

Isso ajusta o terminal para **UTF-8**, evitando que "diária" apareça como "di?ria".  
A GUI (versão com janela) já trata acentos normalmente.

### Via Maven (console)

No diretório do projeto, execute:

```bash
mvn clean package
```

Depois, rode a aplicação de console:

```bash
mvn exec:java "-Dexec.mainClass=com.carin.projetojava.taskmanager.TaskManagerApplication"
```

### Via Maven (interface gráfica / janela)

Para abrir a versão com janela e botões:

```bash
mvn exec:java "-Dexec.mainClass=com.carin.projetojava.taskmanager.TaskManagerGuiApplication"
```

Para usar a interface em **inglês** (GUI ou console):

```bash
mvn exec:java "-Dexec.mainClass=com.carin.projetojava.taskmanager.TaskManagerGuiApplication" "-Dlocale=en"
```

### Via Maven (REST API)

Para subir a API HTTP na porta 8080 (usa o mesmo `tasks.json`):

```bash
mvn spring-boot:run
```

A base da API é `http://localhost:8080/api/tasks`. Exemplos:

- `GET http://localhost:8080/api/tasks` — listar todas.
- `GET http://localhost:8080/api/tasks?priority=ALTA&status=PENDENTE` — listar com filtro.
- `POST http://localhost:8080/api/tasks` com body `{"titulo":"Teste","descricao":"","prioridade":"MEDIA"}`.

Ou execute o JAR gerado (aponta para a classe principal da API):

```bash
mvn clean package
java -jar target/task-manager-cli-1.0.0.jar
```

## Como funciona a aplicação (passo a passo)

### Fluxo geral

1. Ao iniciar (console ou GUI), a aplicação:
   - Descobre o diretório do usuário (`user.home`).
   - Define o caminho do arquivo `tasks.json` dentro da pasta `.task-manager-cli`.
   - Carrega as tarefas salvas anteriormente (se o arquivo existir).
2. O usuário interage pela interface escolhida:
   - **Console**: via menu de texto e entradas pelo teclado.
   - **GUI**: via cliques em botões e formulários em janelas.
3. Para cada operação (criar, atualizar, remover), o código passa pelo `TaskService`, que:
   - Valida dados de entrada.
   - Usa o `TaskRepository` para manter as tarefas em memória.
4. Após alterações, a lista de tarefas é salva novamente em `tasks.json` via `TaskStorage`.

### Usando a versão console

1. O menu apresenta as opções:
   - Criar nova tarefa.
   - Listar tarefas.
   - Listar com filtro (por prioridade e/ou status).
   - Atualizar status de tarefa.
   - Editar título/descrição.
   - Remover tarefa.
   - Sair.
2. Após qualquer alteração, os dados são gravados em JSON.

### Usando a versão gráfica (GUI)

1. A janela principal mostra uma tabela com todas as tarefas.
2. Você pode:
   - **Adicionar**: abre formulário para título, descrição e prioridade.
   - **Editar**: altera título e descrição da tarefa selecionada.
   - **Filtros**: combos "Filtrar por prioridade" e "Filtrar por status" para exibir apenas as tarefas desejadas.
   - **Marcar como Em andamento** / **Marcar como Concluída**: altera o status da tarefa selecionada.
   - **Remover**: exclui a tarefa selecionada (mediante confirmação).
   - **Recarregar**: atualiza a tabela.
3. Toda alteração é persistida no mesmo arquivo `tasks.json`. A API REST usa o mesmo arquivo quando em execução.

## Como rodar os testes

```bash
mvn test
```

# gerenciador-de-tarefas-java
