
<div align="center">

# UbiDarpio

### SISTEMA INTELIGENTE DE GESTÃO PARA HAMBURGUERIAS

**Tecnologia que conecta cada pedido.**

<img src="https://capsule-render.vercel.app/api?type=waving&color=0:0D1117,45:1F2937,75:E63946,100:F4B400&height=130&section=header&text=UBIDARPIO&fontSize=45&fontColor=FFFFFF&animation=fadeIn&fontAlignY=37" width="100%" alt="Banner UbiDarpio"/>

<img src="https://img.shields.io/badge/STATUS-EM%20DESENVOLVIMENTO-F4B400?style=for-the-badge&labelColor=0D1117" alt="Status" />
<img src="https://img.shields.io/badge/VERSÃO-MVP%201.0-E63946?style=for-the-badge&labelColor=0D1117" alt="Versão" />
<img src="https://img.shields.io/badge/EQUIPE-3%20DEVS-161B22?style=for-the-badge&labelColor=E63946" alt="Equipe" />

<br><br>

**Do balcão à cozinha. Tudo conectado.**

Uma solução desktop que integra atendimento, gerenciamento de pedidos e operações da cozinha em tempo real.

</div>

---

<div align="center">

## <img src="https://cdn.jsdelivr.net/npm/lucide-static@0.468.0/icons/monitor.svg" width="23" alt=""/> SOBRE O PROJETO

</div>

O **UbiDarpio** é um sistema de gestão desenvolvido para hamburguerias, com o objetivo de tornar o atendimento mais rápido, organizado e eficiente.

O projeto propõe uma plataforma desktop construída com **Java e JavaFX**, utilizando arquitetura **MVC (Model-View-Controller)**, banco de dados **MySQL**, **API REST** e **WebSocket**.

O sistema permitirá registrar pedidos, gerenciar produtos, confirmar pagamentos e acompanhar o preparo na cozinha por meio do **UbiChef**, um módulo específico de gerenciamento de pedidos em tempo real.

O desenvolvimento é realizado como projeto acadêmico, com foco na aplicação prática de conhecimentos em Engenharia de Software, Programação Orientada a Objetos, Banco de Dados e Integração de Sistemas.

---

<div align="center">

## <img src="https://cdn.jsdelivr.net/npm/lucide-static@0.468.0/icons/workflow.svg" width="23" alt=""/> ARQUITETURA DO SISTEMA

**JavaFX + API REST + WebSocket + MySQL**

</div>

```mermaid
flowchart TD
    A["UBIDARPIO | ATENDIMENTO"]
    B["SERVIDOR JAVA | API REST"]
    C[("MYSQL | BANCO DE DADOS")]
    D["WEBSOCKET | TEMPO REAL"]
    E["UBICHEF | COZINHA"]

    A <-->|HTTP / JSON| B
    B <-->|JDBC| C
    B --> D
    D --> E
    E -->|Atualização de status via API| B

    style A fill:#1F2937,stroke:#F4B400,color:#FFFFFF
    style B fill:#E63946,stroke:#E63946,color:#FFFFFF
    style C fill:#1F2937,stroke:#F4B400,color:#FFFFFF
    style D fill:#F4B400,stroke:#F4B400,color:#111111
    style E fill:#1F2937,stroke:#E63946,color:#FFFFFF
```

<div align="center">

### FLUXO OPERACIONAL

**01. Atendimento** → **02. Pedido** → **03. Pagamento** → **04. UbiChef** → **05. Retirada**

</div>

---

<div align="center">

## <img src="https://cdn.jsdelivr.net/npm/lucide-static@0.468.0/icons/layers.svg" width="23" alt=""/> FUNCIONALIDADES PREVISTAS

</div>

| Módulo | Funcionalidade |
|:---|:---|
| **Autenticação** | Acesso ao sistema por administrador |
| **Cardápio** | Cadastro, consulta, atualização e desativação de produtos |
| **Atendimento** | Registro e gerenciamento de pedidos |
| **Pagamentos** | Confirmação manual de pagamentos |
| **UbiChef** | Visualização dos pedidos na cozinha em tempo real |
| **Status** | Acompanhamento das etapas de preparo |
| **Histórico** | Consulta de pedidos realizados |
| **Banco de Dados** | Persistência de informações no MySQL |

---

<div align="center">

## <img src="https://cdn.jsdelivr.net/npm/lucide-static@0.468.0/icons/code-xml.svg" width="23" alt=""/> STACK TECNOLÓGICA

### Linguagem e Interface

<img src="https://img.shields.io/badge/JAVA-E63946?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java"/>
<img src="https://img.shields.io/badge/JAVAFX-F4B400?style=for-the-badge&logoColor=black" alt="JavaFX"/>
<img src="https://img.shields.io/badge/CSS-1572B6?style=for-the-badge&logo=css&logoColor=white" alt="CSS"/>

### Back-end e Banco de Dados

<img src="https://img.shields.io/badge/MYSQL-1F2937?style=for-the-badge&logo=mysql&logoColor=white" alt="MySQL"/>
<img src="https://img.shields.io/badge/JDBC-E63946?style=for-the-badge" alt="JDBC"/>
<img src="https://img.shields.io/badge/REST%20API-F4B400?style=for-the-badge&labelColor=1F2937" alt="API REST"/>
<img src="https://img.shields.io/badge/WEBSOCKET-1F2937?style=for-the-badge" alt="WebSocket"/>

### Arquitetura e Ferramentas

<img src="https://img.shields.io/badge/MVC-E63946?style=for-the-badge" alt="MVC"/>
<img src="https://img.shields.io/badge/DAO-F4B400?style=for-the-badge&labelColor=1F2937" alt="DAO"/>
<img src="https://img.shields.io/badge/GIT-F05032?style=for-the-badge&logo=git&logoColor=white" alt="Git"/>
<img src="https://img.shields.io/badge/GITHUB-181717?style=for-the-badge&logo=github&logoColor=white" alt="GitHub"/>

</div>

---

<div align="center">

## <img src="https://cdn.jsdelivr.net/npm/lucide-static@0.468.0/icons/users-round.svg" width="23" alt=""/> EQUIPE DE DESENVOLVIMENTO

### Gabriel | Vitória | Léo

**Três desenvolvedores. Uma visão. Uma solução.**

Somos uma equipe de estudantes de tecnologia unidos pelo propósito de transformar conhecimento acadêmico em soluções reais, combinando criatividade, colaboração e boas práticas de desenvolvimento de software.

<br>

<img
  src="https://github.com/user-attachments/assets/16f52fb3-5fa1-4c23-b4fa-5ecd863e1c65"
  alt="Gabriel, Vitória e Léo - Desenvolvedores do UbiDarpio"
  width="480"
/>

<br><br>

<img src="https://img.shields.io/badge/GABRIEL-DEVELOPER-E63946?style=for-the-badge&labelColor=0D1117" alt="Gabriel" />
<img src="https://img.shields.io/badge/VITÓRIA-DEVELOPER-F4B400?style=for-the-badge&labelColor=0D1117" alt="Vitória" />
<img src="https://img.shields.io/badge/LÉO-DEVELOPER-E63946?style=for-the-badge&labelColor=0D1117" alt="Léo" />

### Transformando ideias em tecnologia.

</div>

---

<div align="center">

## <img src="https://cdn.jsdelivr.net/npm/lucide-static@0.468.0/icons/target.svg" width="23" alt=""/> NOSSA MISSÃO

Desenvolver uma solução que una **tecnologia, usabilidade e eficiência operacional**, proporcionando uma experiência integrada entre o atendimento, a cozinha e a gestão de hamburguerias.

### Planejamos. Desenvolvemos. Evoluímos.

**UbiDarpio — Tecnologia que conecta cada pedido.**

<br>

<img src="https://capsule-render.vercel.app/api?type=waving&color=0:E63946,50:1F2937,100:F4B400&height=100&section=footer" width="100%" alt="Rodapé UbiDarpio"/>

<sub>UbiDarpio © 2026 | Desenvolvido por Gabriel, Vitória e Léo</sub>

</div>
