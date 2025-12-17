# Instruções para Habilitar Geração de PDF

## 📋 Dependência Necessária

Para que a geração de PDF funcione, você precisa adicionar a dependência do **iText** no arquivo `pom.xml`.

### Adicione esta dependência na seção `<dependencies>`:

```xml
<!-- iText para geração de PDF -->
<dependency>
    <groupId>com.itextpdf</groupId>
    <artifactId>itextpdf</artifactId>
    <version>5.5.13.3</version>
</dependency>
```

### Localização no pom.xml:

Adicione após as outras dependências, por exemplo, após a dependência do MapStruct (linha ~80):

```xml
<dependency>
    <groupId>org.mapstruct</groupId>
    <artifactId>mapstruct</artifactId>
    <version>${org.mapstruct.version}</version>
</dependency>

<!-- iText para geração de PDF -->
<dependency>
    <groupId>com.itextpdf</groupId>
    <artifactId>itextpdf</artifactId>
    <version>5.5.13.3</version>
</dependency>
```

## 🔄 Após Adicionar a Dependência

1. **Recarregue o projeto Maven:**
   - No IntelliJ IDEA: Clique com botão direito no `pom.xml` → Maven → Reload Project
   - Ou use o atalho: `Ctrl + Shift + O`

2. **Aguarde o download** da dependência

3. **Compile o projeto** para verificar que não há mais erros

## 🚀 Endpoint Criado

Após adicionar a dependência, o seguinte endpoint estará disponível:

### **GET** `/api/reports/pdf`

**Descrição:** Gera e retorna um relatório em PDF com todos os livros cadastrados

**Resposta:**
- **Content-Type:** `application/pdf`
- **Arquivo:** `relatorio-livros.pdf` (download automático)

**Exemplo de uso:**
```
GET http://localhost:8080/api/reports/pdf
```

## 📊 Conteúdo do PDF

O PDF gerado contém:

- ✅ Título: "Relatório de Livros"
- ✅ Data e hora de geração
- ✅ Tabela com as colunas:
  - ID
  - Título
  - Autores
  - Assuntos
  - Valor (R$)
- ✅ Total de livros no rodapé
- ✅ Formatação profissional com cores e espaçamento

## 🎨 Características do PDF

- Orientação: **Paisagem (A4 rotacionado)**
- Cabeçalho da tabela: **Azul com texto branco**
- Fonte: **Helvetica**
- Formatação automática de valores monetários
- Tratamento de valores nulos (exibe "-")

## 📝 Testando no Postman

Você pode adicionar este endpoint na collection do Postman:

```json
{
    "name": "Gerar Relatório PDF",
    "request": {
        "method": "GET",
        "header": [],
        "url": {
            "raw": "{{baseUrl}}/api/reports/pdf",
            "host": ["{{baseUrl}}"],
            "path": ["api", "reports", "pdf"]
        },
        "description": "Gera e baixa o relatório de livros em formato PDF"
    }
}
```

## ⚠️ Observações

- A biblioteca **iText 5.5.13.3** é a última versão gratuita (LGPL/MPL)
- Versões mais recentes (iText 7+) requerem licença comercial para uso em produção
- O PDF é gerado em memória e retornado como byte array
- Não há necessidade de armazenar o arquivo no servidor
