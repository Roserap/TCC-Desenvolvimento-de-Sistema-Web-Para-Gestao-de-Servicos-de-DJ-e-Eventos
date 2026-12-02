# Sistema Web para Gestão de Serviços de DJ e Eventos

Trabalho de Conclusão de Curso (TCC) apresentado ao curso de **Sistemas de Informação** do **Centro Universitário La Salle do Rio de Janeiro (Unilasalle-RJ)**.

## Sobre o Projeto

O **Sistema DJ** é uma aplicação web desenvolvida para centralizar e automatizar o gerenciamento operacional de empresas e profissionais prestadores de serviços de sonorização, iluminação e DJ para eventos. O sistema substitui controles manuais por uma plataforma integrada para gestão de clientes, agendamento de eventos, alocação de profissionais e controle de inventário de equipamentos.

## Funcionalidades Principais

* **Autenticação e Controle de Acesso:** Login seguro com perfis distintos e painéis dedicados para **Administradores** e **Profissionais (DJs/Técnicos)**.
* **Gestão de Clientes:** Cadastro, consulta, edição e gerenciamento da base de contratantes.
* **Gestão de Profissionais:** Controle de cadastro, disponibilidade e status de atuação dos DJs e equipe técnica.
* **Controle de Equipamentos:** Inventário de aparelhos de som e iluminação com rastreamento de situação (disponível, em uso, manutenção).
* **Agendamento e Gestão de Eventos:** Criação e acompanhamento de eventos por status, vinculando clientes, profissionais responsáveis e equipamentos alocados.
* **Geração de Relatórios:** Consolidação de dados operacionais para apoio à tomada de decisão.

## Tecnologias Utilizadas

* **Back-end:** Java, Spring Boot (Spring Web, Spring Data JPA, Spring Security)
* **Front-end:** HTML5, CSS3, JavaScript (consumo de API REST)
* **Gerenciador de Dependências:** Apache Maven
* **IDE de Desenvolvimento:** Eclipse

## Estrutura do Projeto

```text
sistemadj/
├── src/main/java/br/com/portal/sistemadj/
│   ├── config/        # Configurações de segurança e aplicação
│   ├── controller/    # Controladores REST (Endpoints da API)
│   ├── dto/           # Objetos de transferência de dados (Request/Response)
│   ├── exception/     # Tratamento global de exceções
│   ├── model/         # Entidades JPA e Enums de domínio
│   ├── repository/    # Interfaces de acesso ao banco de dados
│   ├── security/      # Utilitários de controle de sessão
│   └── service/       # Regras de negócio da aplicação
└── src/main/resources/
    ├── static/        # Páginas HTML, folhas de estilo CSS e scripts JS
    └── application.properties
```

## Como Executar o Projeto Localmente

### Pré-requisitos
* Java Development Kit (JDK) 17 ou superior instalado
* Banco de dados configurado conforme o arquivo `src/main/resources/application.properties`
* Maven (ou utilização do Maven Wrapper `mvnw` incluso no projeto)

### Passo a passo
1. Clone este repositório:
   ```bash
   git clone https://github.com/Roserap/TCC-Desenvolvimento-de-Sistema-Web-Para-Gestao-de-Servicos-de-DJ-e-Eventos.git
   ```
2. Acesse a pasta do projeto:
   ```bash
   cd TCC-Desenvolvimento-de-Sistema-Web-Para-Gestao-de-Servicos-de-DJ-e-Eventos
   ```
3. Configure as credenciais do banco de dados no arquivo `src/main/resources/application.properties`.
4. Execute a aplicação via terminal (ou importe como projeto Maven no Eclipse e execute a classe `SistemadjApplication.java`):
   ```bash
   ./mvnw spring-boot:run
   ```
5. Acesse no navegador:
   ```text
   http://localhost:8080/login.html
   ```

## Autor

* **Roberto Salomão Eric Rawicky Parker** — [LinkedIn](https://www.linkedin.com/in/robertosalomao)
* **Orientadora:** Profa. **Thereza Prado Gondim**
