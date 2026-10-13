<div align="center">

# UbiDarpio

### SISTEMA DE GESTÃO INTELIGENTE PARA HAMBURGUERIAS

**Arquitetura, integração e controle operacional em uma solução desktop.**

<img
  src="https://capsule-render.vercel.app/api?type=venom&height=260&color=0:0B0F19,20:111827,45:1F2937,75:E63946,100:F4B400&text=UBIDARPIO&fontColor=FFFFFF&stroke=FFFFFF&fontSize=58&animation=fadeIn&desc=SOFTWARE%20ARCHITECTURE%20%20•%20%20JAVA%20%20•%20%20JAVAFX%20%20•%20%20REST%20API%20%20•%20%20WEBSOCKET%20%20•%20%20MYSQL&descAlignY=70&descSize=16"
  width="100%"
  alt="Banner tecnológico UbiDarpio"
/>

<img
  src="https://readme-typing-svg.demolab.com?font=Orbitron&weight=700&size=18&duration=2800&pause=900&color=F4B400&center=true&vCenter=true&width=1000&lines=Sistema+desktop+para+hamburguerias;Atendimento%2C+cozinha+e+gest%C3%A3o+em+tempo+real;Java+%7C+JavaFX+%7C+MySQL+%7C+REST+API+%7C+WebSocket;Tecnologia+que+conecta+cada+pedido"
  alt="Typing SVG"
/>

<br>

<img src="https://img.shields.io/badge/STATUS-EM%20DESENVOLVIMENTO-F4B400?style=for-the-badge&labelColor=0D1117" alt="Status" />
<img src="https://img.shields.io/badge/VERSÃO-MVP%201.0-E63946?style=for-the-badge&labelColor=0D1117" alt="Versão" />
<img src="https://img.shields.io/badge/ARQUITETURA-MVC-1F2937?style=for-the-badge&labelColor=0D1117" alt="Arquitetura MVC" />
<img src="https://img.shields.io/badge/COMUNICAÇÃO-REST%20API%20%2B%20WEBSOCKET-161B22?style=for-the-badge&labelColor=E63946" alt="Comunicação" />

<br><br>

**Do balcão à cozinha. Tudo conectado por software.**

</div>

---

## <img src="https://cdn.jsdelivr.net/npm/lucide-static@0.468.0/icons/cpu.svg" width="20" alt=""/> Visão Geral

O **UbiDarpio** é um sistema desktop desenvolvido para **gerenciamento de pedidos em hamburguerias**, com foco em **organização operacional, integração entre setores e processamento em tempo real**.

A proposta do projeto é transformar o fluxo interno do estabelecimento em uma solução tecnológica estruturada, conectando:

- **Atendimento no balcão**
- **Gerenciamento de produtos**
- **Registro de pedidos**
- **Confirmação de pagamentos**
- **Comunicação com a cozinha**
- **Atualização de status em tempo real**

O sistema será construído com **Java**, **JavaFX**, **MySQL**, **JDBC**, **API REST** e **WebSocket**, seguindo uma abordagem baseada em **MVC**, **Service** e **DAO**.

---

## <img src="https://cdn.jsdelivr.net/npm/lucide-static@0.468.0/icons/briefcase-business.svg" width="20" alt=""/> Objetivo do Projeto

Desenvolver uma aplicação desktop capaz de **centralizar o fluxo operacional de uma hamburgueria**, oferecendo uma experiência mais eficiente para atendimento e cozinha.

O UbiDarpio busca unir:

- **Tecnologia**
- **Usabilidade**
- **Eficiência**
- **Organização**
- **Integração entre módulos**

Trata-se de um projeto acadêmico com foco em aplicação prática de conceitos de:

- Programação Orientada a Objetos
- Engenharia de Software
- Banco de Dados
- Arquitetura de Sistemas
- Integração Cliente-Servidor

---

## <img src="https://cdn.jsdelivr.net/npm/lucide-static@0.468.0/icons/workflow.svg" width="20" alt=""/> Fluxo Operacional

```mermaid
flowchart LR
    A["Cliente realiza o pedido"] --> B["Atendimento registra no UbiDarpio"]
    B --> C["Pagamento é confirmado"]
    C --> D["Servidor processa e salva o pedido"]
    D --> E["UbiChef recebe o pedido em tempo real"]
    E --> F["Cozinha prepara e altera o status"]
    F --> G["Pedido finalizado e liberado para retirada"]

    style A fill:#1F2937,stroke:#F4B400,color:#FFFFFF
    style B fill:#E63946,stroke:#E63946,color:#FFFFFF
    style C fill:#F4B400,stroke:#F4B400,color:#111111
    style D fill:#161B22,stroke:#58A6FF,color:#FFFFFF
    style E fill:#1F2937,stroke:#E63946,color:#FFFFFF
    style F fill:#161B22,stroke:#F4B400,color:#FFFFFF
    style G fill:#0D1117,stroke:#58A6FF,color:#FFFFFF
```

---

## <img src="https://cdn.jsdelivr.net/npm/lucide-static@0.468.0/icons/network.svg" width="20" alt=""/> Arquitetura do Sistema

O projeto utiliza **servidor centralizado**, permitindo que o módulo de atendimento e o módulo da cozinha funcionem de forma integrada.

```mermaid
flowchart TD
    A["UbiDarpio | Atendimento (JavaFX)"]
    B["Servidor Java | API REST"]
    C["WebSocket | Eventos em tempo real"]
    D[("MySQL | Banco de Dados")]
    E["UbiChef | Cozinha (JavaFX)"]

    A <-->|HTTP / JSON| B
    B <-->|JDBC| D
    B --> C
    C --> E
    E -->|Atualização de status| B

    style A fill:#1F2937,stroke:#F4B400,color:#FFFFFF
    style B fill:#E63946,stroke:#E63946,color:#FFFFFF
    style C fill:#F4B400,stroke:#F4B400,color:#111111
    style D fill:#161B22,stroke:#58A6FF,color:#FFFFFF
    style E fill:#1F2937,stroke:#E63946,color:#FFFFFF
```

### Estrutura conceitual

- **Front-end Desktop:** JavaFX
- **Back-end:** Servidor Java
- **Persistência:** MySQL + JDBC
- **Comunicação:** REST API + WebSocket
- **Padrão arquitetural:** MVC + Service + DAO

---

## <img src="https://cdn.jsdelivr.net/npm/lucide-static@0.468.0/icons/layers-3.svg" width="20" alt=""/> Módulos do Sistema

| Módulo | Responsabilidade |
|---|---|
| **Autenticação** | Acesso ao sistema por login de administrador |
| **Produtos** | Cadastro, consulta, edição e desativação de itens do cardápio |
| **Pedidos** | Registro e gerenciamento dos pedidos realizados no balcão |
| **Pagamentos** | Confirmação manual de pagamento |
| **UbiChef** | Exibição dos pedidos na cozinha em tempo real |
| **Status dos Pedidos** | Controle de preparo e finalização |
| **Histórico** | Consulta e rastreio de pedidos concluídos |
| **Banco de Dados** | Persistência de usuários, produtos, pedidos e pagamentos |

---

## <img src="https://cdn.jsdelivr.net/npm/lucide-static@0.468.0/icons/box.svg" width="20" alt=""/> Funcionalidades da V1

- Login no sistema
- Tela principal de navegação
- Cadastro de produtos
- Consulta de produtos
- Edição de produtos
- Desativação de produtos
- Registro de pedidos
- Observações no pedido
- Confirmação manual de pagamento
- Envio do pedido para a cozinha
- Atualização de status no UbiChef
- Histórico de pedidos
- Integração com banco de dados MySQL

---

## <img src="https://cdn.jsdelivr.net/npm/lucide-static@0.468.0/icons/folder-tree.svg" width="20" alt=""/> Organização do Projeto

```text
ubidarpio/
├── model/
├── view/
├── controller/
├── service/
├── dao/
├── config/
├── api/
└── database/
```

### Camadas

| Camada | Função |
|---|---|
| **Model** | Representa os dados do sistema |
| **View** | Interface gráfica em JavaFX |
| **Controller** | Faz a ligação entre interface e lógica |
| **Service** | Aplica regras de negócio |
| **DAO** | Realiza acesso ao banco de dados |
| **API** | Expõe rotas e integração cliente-servidor |
| **Config** | Centraliza configurações do sistema |

---

## <img src="https://cdn.jsdelivr.net/npm/lucide-static@0.468.0/icons/code-xml.svg" width="20" alt=""/> Stack Tecnológica

### Linguagem, Interface e Persistência

<img src="https://img.shields.io/badge/JAVA-E63946?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java"/>
<img src="https://img.shields.io/badge/JAVAFX-F4B400?style=for-the-badge&logoColor=black" alt="JavaFX"/>
<img src="https://img.shields.io/badge/MYSQL-1F2937?style=for-the-badge&logo=mysql&logoColor=white" alt="MySQL"/>
<img src="https://img.shields.io/badge/JDBC-161B22?style=for-the-badge&labelColor=E63946" alt="JDBC"/>

### Arquitetura e Comunicação

<img src="https://img.shields.io/badge/MVC-E63946?style=for-the-badge" alt="MVC"/>
<img src="https://img.shields.io/badge/SERVICE-F4B400?style=for-the-badge&labelColor=1F2937" alt="Service"/>
<img src="https://img.shields.io/badge/DAO-161B22?style=for-the-badge&labelColor=F4B400" alt="DAO"/>
<img src="https://img.shields.io/badge/REST%20API-1F2937?style=for-the-badge&labelColor=E63946" alt="REST API"/>
<img src="https://img.shields.io/badge/WEBSOCKET-F4B400?style=for-the-badge&labelColor=161B22" alt="WebSocket"/>

### Ferramentas

<img src="https://img.shields.io/badge/GIT-F05032?style=for-the-badge&logo=git&logoColor=white" alt="Git"/>
<img src="https://img.shields.io/badge/GITHUB-181717?style=for-the-badge&logo=github&logoColor=white" alt="GitHub"/>
<img src="https://img.shields.io/badge/TRELLO-0052CC?style=for-the-badge&logo=trello&logoColor=white" alt="Trello"/>

---

## <img src="https://cdn.jsdelivr.net/npm/lucide-static@0.468.0/icons/users-round.svg" width="20" alt=""/> Equipe de Desenvolvimento

<div align="center">

### Gabriel | Vitória | Léo

**Três desenvolvedores. Uma visão. Uma solução.**

Somos uma equipe focada em transformar conceitos acadêmicos em uma solução prática, organizada e tecnicamente bem estruturada.

<img
  src="https://github.com/user-attachments/assets/16f52fb3-5fa1-4c23-b4fa-5ecd863e1c65"
  alt="Equipe de desenvolvimento do UbiDarpio"
  width="480"
/>

<br><br>

<img src="https://img.shields.io/badge/GABRIEL-DESENVOLVEDOR-E63946?style=for-the-badge&labelColor=0D1117" alt="Gabriel"/>
<img src="https://img.shields.io/badge/VITÓRIA-DESENVOLVEDORA-F4B400?style=for-the-badge&labelColor=0D1117" alt="Vitória"/>
<img src="https://img.shields.io/badge/LÉO-DESENVOLVEDOR-E63946?style=for-the-badge&labelColor=0D1117" alt="Léo"/>

</div>

---

## <img src="https://cdn.jsdelivr.net/npm/lucide-static@0.468.0/icons/flag.svg" width="20" alt=""/> Missão do Projeto

Desenvolver uma solução que una **tecnologia, usabilidade e eficiência operacional**, conectando atendimento, cozinha e gestão em uma única plataforma.

### Direcionamento

- **Planejar com clareza**
- **Desenvolver com organização**
- **Integrar com qualidade**
- **Evoluir com consistência**

---

<div align="center">

## UbiDarpio

**Tecnologia que conecta cada pedido.**

<img src="https://capsule-render.vercel.app/api?type=waving&color=0:E63946,50:1F2937,100:F4B400&height=110&section=footer" width="100%" alt="Rodapé"/>

<sub>UbiDarpio © 2026 | Desenvolvido por Gabriel, Vitória e Léo</sub>

</div>
