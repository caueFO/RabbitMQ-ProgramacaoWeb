# League of Legends - Producer de Mensageria com Spring Boot

## Integrantes:
Cauê Ferreira de Oliveira RA: 04241060 
Matheus Yukio Makiyama RA: 04241061


Este projeto implementa um **producer de mensagens** usando RabbitMQ para gerenciar campeões do League of Legends, com persistência em banco de dados H2. O consumer será implementado em um projeto separado.

## 🚀 Tecnologias Utilizadas

- **Spring Boot 3.2.0**
- **Spring Data JPA** (Persistência)
- **Spring AMQP** (RabbitMQ Producer)
- **H2 Database** (Banco em memória)
- **Lombok** (Redução de boilerplate)
- **Maven** (Gerenciamento de dependências)

## 📋 Pré-requisitos

### Para executar localmente:
1. **Java 21** instalado
2. **RabbitMQ** rodando localmente ou via Docker

### Para usar com Docker (RabbitMQ):
```bash
docker-compose up -d
```

## 🛠️ Como executar

1. **Clone o repositório**
2. **Execute o RabbitMQ** (usando o docker-compose fornecido)
3. **Compile e execute a aplicação:**
```bash
./mvnw spring-boot:run
```

## 🔗 Endpoints da API

### Champions
- `GET /api/champions` - Lista todos os campeões
- `GET /api/champions/{id}` - Busca campeão por ID
- `GET /api/champions/role/{role}` - Busca campeões por role
- `GET /api/champions/search?name={name}` - Busca campeões por nome
- `POST /api/champions` - Cria um novo campeão
- `PUT /api/champions/{id}` - Atualiza um campeão
- `DELETE /api/champions/{id}` - Remove um campeão

### Exemplo de JSON para criar/atualizar campeão:
```json
{
  "name": "Yasuo",
  "role": "Assassin",
  "description": "Um espadachim ágil de Ionia que empunha o vento.",
  "powerLevel": 85
}
```

## 🐰 Mensageria RabbitMQ (Producer)

O sistema **envia mensagens** para o RabbitMQ quando:
- **Champion criado** → Exchange: `champion.exchange` | Routing Key: `champion.created`
- **Champion atualizado** → Exchange: `champion.exchange` | Routing Key: `champion.updated`
- **Champion deletado** → Exchange: `champion.exchange` | Routing Key: `champion.deleted`

### Acesso ao RabbitMQ Management:
- URL: http://localhost:15672
- Usuário: `admin`
- Senha: `admin123`

**Nota:** Este projeto só **produz** mensagens. O **consumer** deve ser implementado em um projeto separado que escute essas mensagens do exchange `champion.exchange`.

## 💾 Banco de Dados

### H2 Database (Em Memória):
- **Console H2**: http://localhost:8080/h2-console
- **JDBC URL**: `jdbc:h2:mem:league_of_legends`
- **Usuário**: `sa`
- **Senha**: (vazio)

### Características:
- Banco em memória (dados são perdidos ao reiniciar)
- Tabelas criadas automaticamente via JPA
- DDL-auto configurado como `create-drop`
- SQL logs habilitados para debug

## 📊 Estrutura do Projeto

```
src/main/java/com/school/sptech/
├── LeagueOfLegendsApplication.java     # Classe principal
├── config/
│   ├── RabbitMQConfig.java            # Configuração do exchange
│   └── DataInitializer.java           # Dados iniciais
├── controller/
│   └── ChampionController.java        # Endpoints REST
├── entity/
│   └── Champion.java                  # Entidade JPA
├── repository/
│   └── ChampionRepository.java        # Repositório JPA
├── service/
│   └── ChampionService.java           # Lógica de negócio
└── producer/
    └── ChampionMessageProducer.java   # Produtor de mensagens
```

## 🗄️ Estrutura do Banco

### Tabela: `champions`
| Campo | Tipo | Descrição |
|-------|------|-----------|
| id | BIGINT (PK, AUTO_INCREMENT) | ID único do campeão |
| name | VARCHAR(255) NOT NULL | Nome do campeão |
| role | VARCHAR(255) NOT NULL | Função do campeão |
| description | VARCHAR(500) | Descrição do campeão |
| power_level | INTEGER | Nível de poder |
| created_at | TIMESTAMP | Data/hora de criação |

## 🧪 Como testar

1. **Inicie a aplicação e o RabbitMQ**
2. **Acesse o console H2** em http://localhost:8080/h2-console
3. **Crie um campeão via POST:**
```bash
curl -X POST http://localhost:8080/api/champions \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Yasuo",
    "role": "Assassin", 
    "description": "Um espadachim ágil de Ionia",
    "powerLevel": 85
  }'
```
4. **Verifique no H2 Console** se o registro foi criado na tabela `champions`
5. **Verifique no RabbitMQ Management** se a mensagem foi enviada para o exchange
6. **Consulte os logs** para ver as mensagens sendo produzidas

## 📝 Logs

A aplicação registra todas as operações de:
- Criação, atualização e exclusão de campeões
- Queries SQL executadas (show-sql habilitado)
- **Envio de mensagens para RabbitMQ** (producer logs)

## 🐍 Consumer Python (consumer.py)

Este projeto inclui um **consumer em Python** que processa as mensagens enviadas pelo producer Spring Boot e realiza batalhas entre os campeões recebidos.

### Pré-requisitos para o Consumer:

1. **Python 3.7+** instalado
2. **Biblioteca pika** instalada:
```bash
pip install pika
```

### 🎮 Como executar o Consumer:

1. **Certifique-se de que o RabbitMQ está rodando:**
```bash
docker-compose up -d
```

2. **Execute o consumer Python:**
```bash
python consumer.py
```

### 🎯 Funcionalidades do Consumer:

O consumer escuta **três filas** diferentes:
- `champion.created.queue` - Mensagens de campeões criados
- `champion.updated.queue` - Mensagens de campeões atualizados
- `champion.deleted.queue` - Mensagens de campeões deletados

### ⚔️ Sistema de Batalha:

O consumer possui um sistema de **batalha automática**:
1. **Extrai informações** dos campeões recebidos (nome, role e power level)
2. **Armazena os campeões** em uma lista temporária
3. **Quando recebe 2 ou mais campeões**, inicia uma batalha automática
4. **O vencedor** é determinado pelo maior `powerLevel`
5. **Exibe o resultado** da batalha no console

### 📋 Exemplo de uso completo:

**Terminal 1 - Iniciar RabbitMQ:**
```bash
docker-compose up -d
```

**Terminal 2 - Iniciar Producer (Spring Boot):**
```bash
./mvnw spring-boot:run
```

**Terminal 3 - Iniciar Consumer (Python):**
```bash
python consumer.py
```

**Terminal 4 - Criar campeões via API:**
```bash
# Criar primeiro campeão
curl -X POST http://localhost:8080/api/champions \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Yasuo",
    "role": "Assassin", 
    "description": "Um espadachim ágil de Ionia",
    "powerLevel": 85
  }'

# Criar segundo campeão
curl -X POST http://localhost:8080/api/champions \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Garen",
    "role": "Fighter",
    "description": "Um guerreiro de Demacia",
    "powerLevel": 90
  }'
```

**Resultado no Terminal 3 (Consumer):**
```
[Fila champion.created] Mensagem recebida: Champion criado: Yasuo - Role: Assassin - Power Level: 85
Campeão processado: {'nome': 'Yasuo', 'role': 'Assassin', 'poder': 85}

[Fila champion.created] Mensagem recebida: Champion criado: Garen - Role: Fighter - Power Level: 90
Campeão processado: {'nome': 'Garen', 'role': 'Fighter', 'poder': 90}

BATALHA ENTRE CAMPEÕES!
- Yasuo (Assassin) com poder 85
- Garen (Fighter) com poder 90

 Garen amassou todos com seu poder de: 90
```

### 🔧 Configuração do Consumer:

O consumer se conecta ao RabbitMQ usando:
- **Host**: `localhost`
- **Porta**: `5672`
- **Usuário**: `admin`
- **Senha**: `admin123`

As filas são declaradas como **duráveis** (persistent) para não perder mensagens em caso de reinicialização do RabbitMQ.

### 📊 Fluxo de Mensagens:

```
Spring Boot API (Producer)
    ↓
Champion Exchange
    ↓
Routing Keys:
├── champion.created  → champion.created.queue
├── champion.updated  → champion.updated.queue
└── champion.deleted  → champion.deleted.queue
    ↓
Consumer Python (consumer.py)
    ↓
Sistema de Batalha
```

## 🔗 Integração com Consumer

### Opção 1: Consumer Python (Incluído)
Utilize o arquivo `consumer.py` conforme descrito na seção acima.

### Opção 2: Consumer Spring Boot (Alternativo)

Para criar um projeto consumer em Spring Boot que processe essas mensagens:

1. **Criar projeto Spring Boot** com dependência `spring-boot-starter-amqp`
2. **Configurar conexão** com o mesmo RabbitMQ
3. **Criar filas** e bindings para o exchange `champion.exchange`
4. **Implementar @RabbitListener** para os routing keys:
   - `champion.created`
   - `champion.updated` 
   - `champion.deleted`

## ⚠️ Observações

- **Banco em memória**: Dados são perdidos ao reiniciar a aplicação
- **DDL create-drop**: Tabelas são recriadas a cada reinicialização
- **Dados de exemplo**: 5 campeões são inseridos automaticamente na inicialização
- **Producer apenas**: Este projeto não consome mensagens, apenas as produz
- **Consumer Python**: Processa mensagens e realiza batalhas entre campeões baseado no power level
