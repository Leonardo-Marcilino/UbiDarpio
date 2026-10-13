<div align="center">

<img src="assets/ubidarpio-banner.svg" alt="UbiDarpio: gestão inteligente para hamburguerias" width="100%" />

<br>

<img src="https://img.shields.io/badge/STATUS-EM%20DESENVOLVIMENTO-F4B400?style=for-the-badge&labelColor=111827" alt="Em desenvolvimento" />
<img src="https://img.shields.io/badge/VERS%C3%83O-MVP%201.1-E63946?style=for-the-badge&labelColor=111827" alt="MVP 1.1" />
<img src="https://img.shields.io/badge/ARQUITETURA-MVC%20%2B%20API-334155?style=for-the-badge&labelColor=111827" alt="MVC e API" />

### Três desenvolvedores. Uma visão. Uma solução.

**Do balcão à cozinha. Tudo conectado.**

</div>

---

## Sobre o projeto

O **UbiDarpio** é um sistema **desktop de gestão de pedidos para hamburguerias**, desenvolvido como projeto acadêmico. Seu objetivo é facilitar a operação no balcão e a comunicação com a cozinha por meio de uma interface moderna e de um servidor centralizado.

Na **V1 (MVP)**, o atendente registra os itens e observações do cliente e confirma manualmente o pagamento. Só então o pedido é enviado ao **UbiChef (KDS)**, que exibe a fila de preparo e atualiza seu status até a retirada.

> **Propósito:** transformar conhecimentos de Java, orientação a objetos e arquitetura MVC em uma solução realista, organizada e integrada.

## Fluxo da operação

<div align="center">

`CLIENTE` → `ATENDIMENTO` → `PAGAMENTO CONFIRMADO` → `API` → `UBICHEF` → `RETIRADA`

</div>

| Módulo | Responsabilidade |
|:--|:--|
| **Atendimento** | Registrar pedidos, quantidades, observações e confirmação de pagamento |
| **Cardápio** | Cadastrar, consultar, atualizar e desativar produtos |
| **UbiChef (KDS)** | Receber pedidos liberados e acompanhar a preparação em tempo real |
| **Histórico** | Consultar pedidos e suas situações |
| **Administração** | Acesso único de administrador na V1 |

## Arquitetura e tecnologias

<div align="center">

<img src="https://img.shields.io/badge/Java-E63946?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java" />
<img src="https://img.shields.io/badge/JavaFX-F4B400?style=for-the-badge&logoColor=black" alt="JavaFX" />
<img src="https://img.shields.io/badge/MySQL-111827?style=for-the-badge&logo=mysql&logoColor=white" alt="MySQL" />
<img src="https://img.shields.io/badge/MVC-26384B?style=for-the-badge" alt="MVC" />
<img src="https://img.shields.io/badge/REST_API-E63946?style=for-the-badge" alt="API REST" />
<img src="https://img.shields.io/badge/WebSocket-F4B400?style=for-the-badge&logoColor=black" alt="WebSocket" />
<img src="https://img.shields.io/badge/JDBC-111827?style=for-the-badge" alt="JDBC" />

</div>

```text
JavaFX (Balcão)                  JavaFX (UbiChef / KDS)
        |                                  |
        +--------- REST + WebSocket -------+
                           |
                     Servidor Java
                MVC + Service + DAO
                           |
                         JDBC
                           |
                         MySQL
```

**Padrão de integração:** os campos JSON e os atributos Java correspondentes usam os mesmos nomes em `camelCase`, conforme o contrato da API.

**Escopo futuro:** cardápio online **UbiOrder**, integração com plataformas externas e módulo **UbiDelivery**. Esses recursos não fazem parte do MVP inicial.

## Equipe de desenvolvimento

<div align="center">

### Gabriel • Vitória • Léo

**Planejamos. Desenvolvemos. Evoluímos.**

<img src="https://github.com/user-attachments/assets/16f52fb3-5fa1-4c23-b4fa-5ecd863e1c65" alt="Gabriel, Vitória e Léo — equipe do UbiDarpio" width="480" />

<br><br>

<img src="https://img.shields.io/badge/EQUIPE-03%20DESENVOLVEDORES-E63946?style=for-the-badge&labelColor=111827" alt="Três desenvolvedores" />
<img src="https://img.shields.io/badge/ENTREGA-03.12.2026-F4B400?style=for-the-badge&labelColor=111827" alt="Entrega em 3 de dezembro de 2026" />

</div>

## Nossa missão

Criar uma solução que una **tecnologia, usabilidade e eficiência operacional**, aplicando conhecimentos acadêmicos a um fluxo real de atendimento e preparo de pedidos.

---

<div align="center">

**UbiDarpio — Tecnologia que conecta cada pedido.**

<sub>UbiDarpio © 2026 · Desenvolvido por Gabriel, Vitória e Léo</sub>

</div>

