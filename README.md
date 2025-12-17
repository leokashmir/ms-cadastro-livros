# 📚 MS Cadastro de Livros

Sistema de gerenciamento de cadastro de livros, autores e assuntos desenvolvido com Spring Boot.

## 📋 Índice

- [Sobre o Projeto](#sobre-o-projeto)
- [Tecnologias Utilizadas](#tecnologias-utilizadas)
- [Arquitetura](#arquitetura)
- [Pré-requisitos](#pré-requisitos)
- [Instalação](#instalação)
- [Configuração](#configuração)
- [Endpoints da API](#endpoints-da-api)
- [Modelo de Dados](#modelo-de-dados)
- [Funcionalidades](#funcionalidades)
- [Testes](#testes)
- [Collection do Postman](#collection-do-postman)

---

## 🎯 Sobre o Projeto

O **MS Cadastro de Livros** é um microserviço RESTful para gerenciamento de biblioteca, permitindo o cadastro e controle de:

- 📖 **Livros** - Informações completas sobre livros
- ✍️ **Autores** - Cadastro de autores
- 🏷️ **Assuntos** - Categorização por assuntos
- 📊 **Relatórios** - Geração de relatórios em JSON e PDF

---

## 🚀 Tecnologias Utilizadas

### Backend
- **Java 21**
- **Spring Boot 4.0.0**
- **Spring Data JPA**
- **Spring Web**
- **Spring Validation**

### Banco de Dados
- **PostgreSQL** (Banco principal)
- **Hibernate** (ORM)
- **HikariCP** (Connection Pool)

### Mapeamento e Conversão
- **MapStruct 1.6.3** - Mapeamento entre entidades e DTOs

### Geração de PDF
- **iText 5.5.13.3** - Geração de relatórios em PDF

### Utilitários
- **Lombok** - Redução de boilerplate
- **Validation API** - Validação de dados

### Documentação
- **SpringDoc OpenAPI** - Documentação automática da API

---

## 🏗️ Arquitetura

O projeto segue uma arquitetura em camadas:

```
ms-cadastro-livros/
├── controller/          # Camada de apresentação (REST Controllers)
├── service/            # Camada de negócio
├── repository/         # Camada de acesso a dados
│   └── impl/          # Implementações customizadas
├── model/             # Entidades JPA
├── dto/               # Data Transfer Objects
├── mapper/            # Interfaces MapStruct
└── exceptions/        # Exceções customizadas
```

### Padrões Utilizados
- **DTO Pattern** - Separação entre entidades e objetos de transferência
- **Repository Pattern** - Abstração da camada de dados
- **Service Layer** - Lógica de negócio centralizada
- **Dependency Injection** - Inversão de controle com Spring

---

## 📦 Pré-requisitos

- **Java 21** ou superior
- **Maven 3.8+**
- **PostgreSQL 12+**
- **IntelliJ IDEA** (recomendado) ou outra IDE Java

---

## 🔧 Instalação

### 1. Clone o repositório
```bash
git clone <url-do-repositorio>
cd ms-cadastro-livros
```

### 2. Configure o banco de dados PostgreSQL

Crie o banco de dados:
```sql
CREATE DATABASE biblioteca;
```

### 3. Configure as credenciais

Edite o arquivo `src/main/resources/application.yaml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/biblioteca
    username: seu_usuario
    password: sua_senha
```

### 4. Compile o projeto
```bash
mvn clean install
```

### 5. Execute a aplicação
```bash
mvn spring-boot:run
```

A aplicação estará disponível em: `http://localhost:8080`

---

## ⚙️ Configuração

### Arquivo application.yaml

```yaml
server:
  port: 8080

spring:
  application:
    name: ms-cadastro-livros
  datasource:
    url: jdbc:postgresql://localhost:5432/biblioteca
    username: postgres
    password: master
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
```

### Configurações Importantes

- **Port**: 8080 (padrão)
- **DDL Auto**: `update` (cria/atualiza tabelas automaticamente)
- **Show SQL**: `true` (exibe queries no console)
- **Connection Pool**: HikariCP com máximo de 10 conexões

---

## 🌐 Endpoints da API

### 📖 Livros

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/livros` | Lista todos os livros |
| GET | `/api/livros/{id}` | Busca livro por ID |
| POST | `/api/livros` | Cria novo livro |
| PATCH | `/api/livros/{id}` | Atualiza livro parcialmente |
| DELETE | `/api/livros/{id}` | Deleta livro |

### ✍️ Autores

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/autores` | Lista todos os autores |
| GET | `/api/autores/{id}` | Busca autor por ID |
| POST | `/api/autores` | Cria novo autor |
| PATCH | `/api/autores/{id}` | Atualiza autor parcialmente |
| DELETE | `/api/autores/{id}` | Deleta autor |

### 🏷️ Assuntos

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/assuntos` | Lista todos os assuntos |
| GET | `/api/assuntos/{id}` | Busca assunto por ID |
| POST | `/api/assuntos` | Cria novo assunto |
| PATCH | `/api/assuntos/{id}` | Atualiza assunto parcialmente |
| DELETE | `/api/assuntos/{id}` | Deleta assunto |

### 📊 Relatórios

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/reports` | Retorna relatório em JSON |
| GET | `/api/reports/{id}` | Retorna relatório de um livro |
| GET | `/api/reports/pdf` | Gera e baixa relatório em PDF |

---

## 📊 Modelo de Dados

### Entidades Principais

#### Livro
```java
- id: Integer (PK)
- titulo: String (40 chars, obrigatório)
- editora: String (40 chars, obrigatório)
- edicao: Integer (obrigatório)
- anoPublicacao: String (4 dígitos, obrigatório)
- valor: BigDecimal (obrigatório)
- autores: Set<Autor> (Many-to-Many)
- assuntos: Set<Assunto> (Many-to-Many)
```

#### Autor
```java
- id: Integer (PK)
- nome: String (40 chars, obrigatório)
- livros: Set<Livro> (Many-to-Many)
```

#### Assunto
```java
- id: Integer (PK)
- descricao: String (20 chars, obrigatório)
- livros: Set<Livro> (Many-to-Many)
```

### Relacionamentos

- **Livro ↔ Autor**: Many-to-Many (tabela `livro_autor`)
- **Livro ↔ Assunto**: Many-to-Many (tabela `livro_assunto`)

### View de Relatório

**vw_report**: View que agrega dados de livros com autores e assuntos concatenados

---

## ✨ Funcionalidades

### 🔍 Validações Implementadas

#### Livros
- ✅ Título único (case-insensitive)
- ✅ Validação de campos obrigatórios
- ✅ Validação de tamanho de strings
- ✅ Validação de formato de ano (4 dígitos)
- ✅ Validação de valores monetários

#### Autores
- ✅ Nome único (case-insensitive)
- ✅ Validação de tamanho (máx. 40 caracteres)

#### Assuntos
- ✅ Descrição única (case-insensitive)
- ✅ Validação de tamanho (máx. 20 caracteres)

### 🛡️ Tratamento de Exceções

- `DuplicateBookException` - Livro com título duplicado
- `DuplicateAutorException` - Autor com nome duplicado
- `DuplicateSubjectException` - Assunto com descrição duplicada

### 📄 Geração de PDF

O sistema gera relatórios em PDF com:
- Título e data de geração
- Tabela formatada com dados dos livros
- Cabeçalho colorido
- Total de registros
- Download automático

---

## 🧪 Testes

### Executar testes
```bash
mvn test
```

### Cobertura de testes
```bash
mvn clean verify
```

---

## 📮 Collection do Postman

Uma collection completa do Postman está disponível em:
```
postman/MS-Cadastro-Livros.postman_collection.json
```

### Importar no Postman
1. Abra o Postman
2. Clique em **Import**
3. Selecione o arquivo `MS-Cadastro-Livros.postman_collection.json`
4. Configure a variável `baseUrl` para `http://localhost:8080`

---

## 📝 Exemplos de Uso

### Criar um Livro

**POST** `/api/livros`

```json
{
  "titulo": "Clean Code",
  "editora": "Prentice Hall",
  "edicao": 1,
  "anoPublicacao": "2008",
  "valor": 89.90,
  "autores": [
    {
      "id": 1
    }
  ],
  "assuntos": [
    {
      "id": 1
    }
  ]
}
```

### Criar um Autor

**POST** `/api/autores`

```json
{
  "nome": "Robert C. Martin"
}
```

### Criar um Assunto

**POST** `/api/assuntos`

```json
{
  "descricao": "Programação"
}
```

### Gerar Relatório PDF

**GET** `/api/reports/pdf`

Retorna um arquivo PDF para download com todos os livros cadastrados.

---

## 🗂️ Estrutura do Banco de Dados

### Tabelas Principais

```sql
-- Livro
CREATE TABLE livro (
    codi SERIAL PRIMARY KEY,
    titulo VARCHAR(40) NOT NULL,
    editora VARCHAR(40) NOT NULL,
    edicao INTEGER NOT NULL,
    anopublicacao VARCHAR(4) NOT NULL,
    valor DECIMAL(10,2) NOT NULL
);

-- Autor
CREATE TABLE autor (
    codau SERIAL PRIMARY KEY,
    nome VARCHAR(40) NOT NULL
);

-- Assunto
CREATE TABLE assunto (
    codas SERIAL PRIMARY KEY,
    descricao VARCHAR(20) NOT NULL
);

-- Livro_Autor (Many-to-Many)
CREATE TABLE livro_autor (
    livro_codi INTEGER REFERENCES livro(codi),
    autor_codau INTEGER REFERENCES autor(codau),
    ordem_autoria INTEGER,
    PRIMARY KEY (livro_codi, autor_codau)
);

-- Livro_Assunto (Many-to-Many)
CREATE TABLE livro_assunto (
    livro_codi INTEGER REFERENCES livro(codi),
    assunto_codas INTEGER REFERENCES assunto(codas),
    data_classificacao TIMESTAMP,
    relevancia INTEGER,
    PRIMARY KEY (livro_codi, assunto_codas)
);
```

---

## 🤝 Contribuindo

1. Faça um fork do projeto
2. Crie uma branch para sua feature (`git checkout -b feature/MinhaFeature`)
3. Commit suas mudanças (`git commit -m 'Adiciona MinhaFeature'`)
4. Push para a branch (`git push origin feature/MinhaFeature`)
5. Abra um Pull Request

---

## 📄 Licença

Este projeto está sob a licença MIT.

---

## 👥 Autores

Desenvolvido como parte de um projeto de gerenciamento de biblioteca.

---

## 📞 Suporte

Para questões e suporte, abra uma issue no repositório do projeto.

---

## 🔄 Versão

**Versão atual**: 0.0.1-SNAPSHOT

---

## 📚 Documentação Adicional

- [Instruções para geração de PDF](INSTRUCOES_PDF.md)
- [Collection do Postman](postman/MS-Cadastro-Livros.postman_collection.json)

---

**Desenvolvido com ❤️ usando Spring Boot**
