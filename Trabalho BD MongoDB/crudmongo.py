from pymongo import MongoClient
from bson.objectid import ObjectId

# --- CONFIGURAÇÃO DA CONEXÃO ---
CONNECTION_STRING = "mongodb://ec2-3-94-166-168.compute-1.amazonaws.com:27017/"
client = MongoClient(CONNECTION_STRING)
db = client['meubancoecommerce']

# --- CRUD PARA A COLEÇÃO 'clientes' ---
def criar_cliente(nome, email, data_nascimento):
    clientes = db.clientes
    novo_cliente = {"nome": nome, "email": email, "data_nascimento": data_nascimento}
    result = clientes.insert_one(novo_cliente)
    print(f"Cliente criado com ID: {result.inserted_id}")

def ler_clientes():
    clientes = db.clientes
    for cliente in clientes.find():
        print(cliente)

def atualizar_email_cliente(nome, novo_email):
    clientes = db.clientes
    clientes.update_one({"nome": (nome)}, {"$set": {"email": novo_email}})
    print("Cliente atualizado.")

def deletar_cliente(nome):
    clientes = db.clientes
    clientes.delete_one({"nome": nome})
    print("Cliente deletado.")



# --- CRUD PARA A COLEÇÃO 'produtos' ---
def criar_produto(nome, valor, cnpjfornecedor, categoria_id, estoque_qtd):
    produtos = db.produtos
    novo_produto = {
        "nome": nome,
        "valor": valor,
        "categoria_id": ObjectId(categoria_id),
        "fornecedores": {"CNPJ": cnpjfornecedor},
        "estoque": {"quantidade": estoque_qtd, "tipo": "Fisico"}
    }
    result = produtos.insert_one(novo_produto)
    print(f"Produto criado com ID: {result.inserted_id}")

def ler_produtos():
    produtos = db.produtos
    for produto in produtos.find():
        print(produto)

def atualizar_estoque_produto(id_produto, nova_quantidade):
    produtos = db.produtos
    produtos.update_one({"_id": ObjectId(id_produto)}, {"$set": {"estoque.quantidade": nova_quantidade}})
    print("Estoque atualizado.")

def deletar_produto(id_produto):
    produtos = db.produtos
    produtos.delete_one({"_id": ObjectId(id_produto)})
    print("Produto deletado.")




# --- CRUD PARA A COLEÇÃO 'carrinho' ---
def adicionar_ou_atualizar_item_carrinho(cliente_id, produto_id, quantidade):

    # Primeiro, verifica se o item já está no carrinho
    clientes = db.clientes
    cliente = clientes.find_one(
        {"_id": ObjectId(cliente_id), "carrinho.itens.produto_id": ObjectId(produto_id)}
    )

    produtos_collection = db.produtos
    produto = produtos_collection.find_one({"_id": ObjectId(produto_id)})

    if not produto:
        print(f"Erro: Produto com ID {produto_id} não encontrado.")
        return

    nome_produto = produto.get("nome", "Nome não encontrado")

    cliente = clientes.find_one(
        {"_id": ObjectId(cliente_id), "carrinho.itens.produto_id": ObjectId(produto_id)}
    )

    if cliente:
        # Se o item existe, atualiza a quantidade (UPDATE)
        print(f"Produto '{nome_produto}' já existe no carrinho. Atualizando quantidade...")
        clientes = db.clientes
        clientes.update_one(
            {"_id": ObjectId(cliente_id), "carrinho.itens.produto_id": ObjectId(produto_id)},
            {"$inc": {"carrinho.itens.$.quantidade": quantidade}} 
        )
    else:
        # Se o item não existe, adiciona ao array (CREATE)
        print(f"Produto {nome_produto} não encontrado no carrinho. Adicionando...")
        novo_item = {
            "produto_id": ObjectId(produto_id),
            "nome_produto": nome_produto,
            "quantidade": quantidade
        }
        clientes.update_one(
            {"_id": ObjectId(cliente_id)},
            {"$push": {"carrinho.itens": novo_item}}
        )
    print("Operação no carrinho concluída.")

def ler_carrinho_do_cliente(cliente_id):
    
    # Projeção para retornar apenas o campo do carrinho
    clientes = db.clientes
    resultado = clientes.find_one(
        {"_id": ObjectId(cliente_id)},
        {"carrinho.itens": 1, "_id": 0}
    )
    
    if resultado and "carrinho" in resultado and resultado["carrinho"]["itens"]:
        print("Itens no carrinho:")
        for item in resultado["carrinho"]["itens"]:
            print(f"- Produto ID: {item['produto_id']}, Quantidade: {item['quantidade']}")
    else:
        print("Carrinho está vazio ou não existe.")
    
    return resultado

def remover_item_do_carrinho(cliente_id, produto_id):
    
    clientes = db.clientes
    clientes.update_one(
        {"_id": ObjectId(cliente_id)},
        {"$pull": {"carrinho.itens": {"produto_id": ObjectId(produto_id)}}} # $pull remove do array
    )
    print("Item removido do carrinho.")

def limpar_carrinho(cliente_id):
    
    clientes = db.clientes
    clientes.update_one(
        {"_id": ObjectId(cliente_id)},
        {"$set": {"carrinho.itens": []}} # $set substitui o valor do campo
    )
    print("Carrinho limpo.")


    client.close()