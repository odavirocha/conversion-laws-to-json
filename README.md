<h1 align="center"> CONVERSOR DE LEIS PARA JSON </h1>
<p align="center">
  <img alt="Demonstração da limpeza do HTML da Lei do Inquilinato e da conversão dos artigos em JSON" src="assets/preview.gif">
</p>

Este conversor lê a [Lei nº 8.245/1991 no portal do Planalto](https://www.planalto.gov.br/ccivil_03/leis/l8245.htm) e gera **um arquivo JSON por artigo**. Assim, a aplicação que usa esses dados pode consultar cada artigo pelo número sem precisar processar o HTML da lei.

Este projeto serve de apoio ao [fair-clause](https://github.com/odavirocha/fair-clause). Os artigos extraídos serão utilizados por um sistema de inteligência artificial com RAG para identificar possíveis irregularidades em contratos de locação com base na [Lei do Inquilinato](https://www.planalto.gov.br/ccivil_03/leis/l8245.htm).

## Como executar

### Pré-requisitos

- Git
- JDK 17
- Maven
- Conexão com a internet

### Clone o repositório

```sh
git clone https://github.com/odavirocha/conversion-laws-to-json.git
```

### Acesse o diretório do projeto

```sh
cd conversion-laws-to-json
```

### Execute o conversor

```sh
mvn compile exec:java "-Dexec.mainClass=com.odavirocha.Main"
```

Os arquivos JSON serão gerados na pasta `articles/`, na raiz do projeto.

## Formato dos dados

O arquivo `articles/lei-8245-1991-art-10.json`, por exemplo, contém:

```json
  {
    "id": "10",
    "texto": "Art. 10. Morrendo o locador, a locação transmite-se aos herdeiros.\n"
  }
```

## Como funciona a extração

1. O **jsoup** baixa a página do Planalto e lê o HTML com a codificação Windows-1252.
2. O conversor remove:
    - Trechos tachados; 
    - Artigos, parágrafos, incisos e alíneas **vetados**.
3. O **Jackson** grava cada artigo em JSON.

> [!NOTE]
> A URL, as regras de limpeza e os nomes dos arquivos são específicos da Lei do Inquilinato. Para adaptar o conversor a outra legislação,
> revise o [HTMLHandler.java](src/main/java/com/odavirocha/HTMLHandler.java) e a estrutura HTML da lei desejada.

> [!WARNING]
> O conversor não possui tratamento específico para dispositivos revogados. Entretanto, trechos tachados são removidos independentemente do motivo da alteração.