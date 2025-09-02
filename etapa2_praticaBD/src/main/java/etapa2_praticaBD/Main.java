package etapa2_praticaBD;

public class Main {
	 public static void main(String[] args) {
		 	Crud crud = new Crud();
		 	
		 	crud.limparBanco();
		 	crud.inicializarBanco();
	        System.out.println("### INICIANDO DEMONSTRAÇÃO CRUD ###\n");

	        // --- Demonstração CLIENTE ---
	        System.out.println("=====================================");
	        System.out.println("### CRUD Tabela: Cliente ###");
	        System.out.println("=====================================");
	        crud.createCliente(4, "Marcos", "Marcos.silva@email.com", "1990-05-15 00:00:00");
	        crud.createCliente(5, "Henrique", "Henrique.santos@email.com", "1988-11-20 00:00:00");
	        
	        crud.readClientes();
	        
	        crud.updateClienteEmail(4, "Marcos.novo.email@email.com");
	        
	        crud.readClientes();
	        
	        crud.deleteCliente(5);
	        
	        crud.readClientes();
	        
	        // --- Demonstração PRODUTO ---
	        System.out.println("\n=====================================");
	        System.out.println("### CRUD Tabela: Produto ###");
	        System.out.println("=====================================");
	        crud.createProduto(103, "Notebook Gamer", 4500.99);
	        crud.createProduto(104, "Mouse sem Fio", 120.50);
	        crud.createProduto(105, "Notebook Gamer", 4500.99);
	        crud.createProduto(106, "Mouse sem Fio", 120.50);
	        
	        crud.readProdutos();
	        
	        crud.updateProdutoValor(106, 350.00);
	        
	        crud.readProdutos();
	        
	        crud.deleteProduto(103);
	        
	        crud.readProdutos();
	        
	        // --- Demonstração FORNECEDOR ---
	        System.out.println("\n=====================================");
	        System.out.println("### CRUD Tabela: Fornecedor ###");
	        System.out.println("=====================================");
	        crud.createFornecedor(12345678, "Tech Imports", "(11) 98765-4321", "Rua das Peças, 123");
	        crud.createFornecedor(87654321, "Eletrônicos Nacionais", "(21) 91234-5678", "Av. Brasil, 456");
	        
	        crud.readFornecedores();
	        
	        crud.updateFornecedorTelefone(12345678, "(11) 99999-8888");
	        
	        crud.readFornecedores();
	        
	        crud.deleteFornecedor(87654321);
	        
	        crud.createFornecedor(87654322, "SEBRAS", "(91) 91234-5678", "Av. tancredo, 666");
	        
	        crud.readFornecedores();
	        
	        System.out.println("\n### DEMONSTRAÇÃO FINALIZADA ###");
	    }
}
