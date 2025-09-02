from pymongo import MongoClient
from bson.objectid import ObjectId
import time

# --- PREENCHA COM SUA STRING DE CONEXÃO DO MONGODB ---
CONNECTION_STRING = "mongodb://ec2-3-94-166-168.compute-1.amazonaws.com:27017/"
client = MongoClient(CONNECTION_STRING)
db = client['meubancoecommerce']
clientes_collection = db.clientes

# --- SCRIPT DE DEMONSTRAÇÃO ---
if __name__ == "__main__":
    
    # 1. CREATE
    print("\n[CREATE] Inserindo um novo cliente: 'Maria Teste'...")
    novo_cliente = {"nome": "Paulo Gabriel", "email": "paulo.teste@email.com"}
    result = clientes_collection.insert_one(novo_cliente)
    id_cliente_teste = result.inserted_id
    print(f"Cliente criado com sucesso! ID: {id_cliente_teste}")
    time.sleep(2)

    # 2. READ (Confirmação)
    print(f"\n[READ] Lendo os dados do cliente ID {id_cliente_teste}...")
    cliente = clientes_collection.find_one({"_id": id_cliente_teste})
    print("Dados encontrados:", cliente)
    time.sleep(2)

    # 3. UPDATE
    novo_email = "paulobiel.teste.ATUALIZADO@email.com"
    print(f"\n[UPDATE] Atualizando o email do cliente ID {id_cliente_teste} para '{novo_email}'...")
    clientes_collection.update_one(
        {"_id": id_cliente_teste},
        {"$set": {"email": novo_email}}
    )
    print("Cliente atualizado.")
    time.sleep(2)

    # 4. READ (Verificação da atualização)
    print(f"\n[READ] Verificando a atualização do cliente ID {id_cliente_teste}...")
    cliente_atualizado = clientes_collection.find_one({"_id": id_cliente_teste})
    print("Dados atualizados:", cliente_atualizado)
    time.sleep(2)

    # 5. DELETE
    print(f"\n[DELETE] Deletando o cliente ID {id_cliente_teste}...")
    clientes_collection.delete_one({"_id": id_cliente_teste})
    print("Cliente deletado.")
    time.sleep(2)

    # 6. READ (Confirmação da deleção)
    print(f"\n[READ] Tentando encontrar o cliente ID {id_cliente_teste} novamente...")
    cliente_deletado = clientes_collection.find_one({"_id": id_cliente_teste})
    if not cliente_deletado:
        print("Cliente não encontrado, como esperado.")
    else:
        print("ERRO: Cliente ainda existe no banco.")

    client.close()