import pika
import re

credentials = pika.PlainCredentials('admin', 'admin123')
connection = pika.BlockingConnection(
    pika.ConnectionParameters(
        host='localhost',
        port=5672,
        credentials=credentials
    )
)
channel = connection.channel()

# Lista de campeões recebidos
campeoes = []

def extrair_campeao(mensagem):
    """
    Extrai nome e poder de uma mensagem do tipo:
    "Champion criado: Garen - Role: Fighter - Power Level: 90"
    """
    padrao = r"Champion (?:criado|atualizado|deletado): (\w+) - Role: (\w+) - Power Level: (\d+)"
    match = re.search(padrao, mensagem)
    if match:
        nome = match.group(1)
        role = match.group(2)
        poder = int(match.group(3))
        return {"nome": nome, "role": role, "poder": poder}
    return None

def batalhar():
    """
    Faz uma batalha entre dois ou mais campeões recebidos
    """
    global campeoes
    if len(campeoes) < 2:
        return
    
    print("\nBATALHA ENTRE CAMPEÕES!")
    for c in campeoes:
        print(f"- {c['nome']} ({c['role']}) com poder {c['poder']}")

    vencedor = max(campeoes, key=lambda c: c["poder"])
    print(f"\n {vencedor['nome']} amassou todos com seu poder de:{vencedor['poder']}\n")

    # Limpar para próximas batalhas
    campeoes = []

def callback(ch, method, properties, body):
    mensagem = body.decode()
    print(f"[Fila {method.routing_key}] Mensagem recebida: {mensagem}")

    campeao = extrair_campeao(mensagem)
    if campeao:
        print(f"Campeão processado: {campeao}")
        campeoes.append(campeao)

        # Quando já tiver pelo menos 2, roda a batalha
        if len(campeoes) >= 2:
            batalhar()
    else:
        print(" Mensagem não reconhecida como campeão.")

# Declarar as filas e consumir
filas = [
    "champion.created.queue",
    "champion.updated.queue",
    "champion.deleted.queue"
]

for fila in filas:
    channel.queue_declare(queue=fila, durable=True)
    channel.basic_consume(queue=fila, on_message_callback=callback, auto_ack=True)

print("Consumidor ouvindo todas as filas...")
channel.start_consuming()
