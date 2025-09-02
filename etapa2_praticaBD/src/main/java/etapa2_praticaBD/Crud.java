package etapa2_praticaBD;

import java.sql.Statement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class Crud {

	public void inicializarBanco() {

		String sqlCreateCategoria = "CREATE TABLE IF NOT EXISTS Categoria ("
				+ "  id_categoria INT PRIMARY KEY NOT NULL,"
				+ "  nome VARCHAR(25) NOT NULL"
				+ ");";

		String sqlCreateCliente = "CREATE TABLE IF NOT EXISTS Cliente ("
				+ "  id_cliente INT PRIMARY KEY NOT NULL,"
				+ "  nome VARCHAR(45) NULL,"
				+ "  email VARCHAR(45) NULL,"
				+ "  data_nascimento TIMESTAMP NULL" 
				+ ");";

		String sqlCreateCarrinho = "CREATE TABLE IF NOT EXISTS Carrinho ("
				+ "  id_carrinho INT PRIMARY KEY NOT NULL,"
				+ "  Cliente_id_cliente INT NOT NULL,"
				+ "  CONSTRAINT fk_Carrinho_Cliente1"
				+ "    FOREIGN KEY (Cliente_id_cliente)"
				+ "    REFERENCES Cliente (id_cliente)"
				+ "    ON DELETE NO ACTION ON UPDATE NO ACTION"
				+ ");";
		

		String sqlCreateProduto = "CREATE TABLE IF NOT EXISTS Produto ("
				+ "  id_produto INT PRIMARY KEY NOT NULL,"
				+ "  nome VARCHAR(45) NOT NULL,"
				+ "  valor DECIMAL(10,2) NOT NULL,"
				+ "  Carrinho_id_carrinho INT NOT NULL,"
				+ "  Categoria_id_categoria INT NOT NULL,"
				+ "  CONSTRAINT fk_Produto_Carrinho1"
				+ "    FOREIGN KEY (Carrinho_id_carrinho)"
				+ "    REFERENCES Carrinho (id_carrinho),"
				+ "  CONSTRAINT fk_Produto_Categoria1"
				+ "    FOREIGN KEY (Categoria_id_categoria)"
				+ "    REFERENCES Categoria (id_categoria)"
				+ ");";

		String sqlCreateFornecedor = "CREATE TABLE IF NOT EXISTS Fornecedor ("
				+ "  cnpj INT PRIMARY KEY NOT NULL,"
				+ "  telefone VARCHAR(20) NOT NULL,"
				+ "  nome VARCHAR(45) NOT NULL,"
				+ "  endereco VARCHAR(45) NOT NULL"
				+ ");";

		
		try (Connection conn = ConexaoDatabase.getConnection(); Statement stmt = conn.createStatement()) {

			stmt.execute(sqlCreateCategoria);
			stmt.execute(sqlCreateCliente);
			stmt.execute(sqlCreateCarrinho);
			stmt.execute(sqlCreateProduto);
			stmt.execute(sqlCreateFornecedor);
			

			
			stmt.execute("INSERT INTO Categoria (id_categoria, nome) VALUES (1, 'Eletrônicos') ON CONFLICT (id_categoria) DO NOTHING;");
			stmt.execute("INSERT INTO Cliente (id_cliente, nome) VALUES (999, 'Cliente Padrão') ON CONFLICT (id_cliente) DO NOTHING;");
			stmt.execute("INSERT INTO Carrinho (id_carrinho, Cliente_id_cliente) VALUES (1, 999) ON CONFLICT (id_carrinho) DO NOTHING;");

		} catch (SQLException e) {
			System.err.println("Erro ao inicializar o banco de dados!");
			e.printStackTrace();
		}
	}


	public void limparBanco() {
		
		String sqlTruncate = "TRUNCATE TABLE Produto, Carrinho, Fornecedor, Cliente, Categoria RESTART IDENTITY CASCADE;";

		try (Connection conn = ConexaoDatabase.getConnection(); Statement stmt = conn.createStatement()) {

			
			stmt.execute(sqlTruncate);
			
			inicializarDadosBase(stmt);
			

		} catch (SQLException e) {
			System.err.println("Erro ao limpar o banco de dados!");
			e.printStackTrace();
		}
	}
	
	
	private void inicializarDadosBase(Statement stmt) throws SQLException {
		
		stmt.execute("INSERT INTO Categoria (id_categoria, nome) VALUES (1, 'Eletrônicos') ON CONFLICT (id_categoria) DO NOTHING;");
		stmt.execute("INSERT INTO Cliente (id_cliente, nome) VALUES (999, 'Cliente Padrão') ON CONFLICT (id_cliente) DO NOTHING;");
		stmt.execute("INSERT INTO Carrinho (id_carrinho, Cliente_id_cliente) VALUES (1, 999) ON CONFLICT (id_carrinho) DO NOTHING;");
		
	}

	
	public  void createCliente(int id, String nome, String email, String dataNascimento) {
		String sql = "INSERT INTO Cliente(id_cliente, nome, email, data_nascimento) VALUES(?, ?, ?, ?)";
		try (Connection conn = ConexaoDatabase.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, id);
			pstmt.setString(2, nome);
			pstmt.setString(3, email);

			
			if (dataNascimento != null && !dataNascimento.isEmpty()) {
				pstmt.setTimestamp(4, Timestamp.valueOf(dataNascimento));
			} else {
				pstmt.setNull(4, java.sql.Types.TIMESTAMP);
			}

			pstmt.executeUpdate();
			System.out.println("-> [CREATE] Cliente '" + nome + "' inserido com sucesso!");
		} catch (SQLException e) {
			System.err.println(e.getMessage());
		} catch (IllegalArgumentException e) {
			System.err.println("Erro de formato na data de nascimento. Use o formato 'YYYY-MM-DD HH:MM:SS'.");
			System.err.println(e.getMessage());
		}
	}

	public static void readClientes() {
		String sql = "SELECT id_cliente, nome, email, data_nascimento FROM Cliente";
		System.out.println("\n--- [READ] Lendo tabela Cliente ---");
		try (Connection conn = ConexaoDatabase.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
			while (rs.next()) {
				System.out.println("ID: " + rs.getInt("id_cliente") + ", Nome: " + rs.getString("nome") +" Email: "+ rs.getString("email"));
			}
			System.out.println("------------------------------------");
		} catch (SQLException e) {
			System.err.println(e.getMessage());
		}
	}

	public  void updateClienteEmail(int id, String novoEmail) {
		String sql = "UPDATE Cliente SET email = ? WHERE id_cliente = ?";
		try (Connection conn = ConexaoDatabase.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, novoEmail);
			pstmt.setInt(2, id);
			if (pstmt.executeUpdate() > 0)
				System.out.println("-> [UPDATE] Email do cliente ID " + id + " atualizado!");
		} catch (SQLException e) {
			System.err.println(e.getMessage());
		}
	}

	public  void deleteCliente(int id) {
		String sql = "DELETE FROM Cliente WHERE id_cliente = ?";
		try (Connection conn = ConexaoDatabase.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, id);
			if (pstmt.executeUpdate() > 0)
				System.out.println("-> [DELETE] Cliente ID " + id + " deletado!");
		} catch (SQLException e) {
			System.err.println(e.getMessage());
		}
	}

	// --- CRUD para a tabela Produto ---
	public  void createProduto(int id, String nome, double valor) {
		String sql = "INSERT INTO Produto(id_produto, nome, valor, Carrinho_id_carrinho, Categoria_id_categoria) VALUES(?, ?, ?, ?, ?)";
		try (Connection conn = ConexaoDatabase.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, id);
			pstmt.setString(2, nome);
			pstmt.setDouble(3, valor);
			pstmt.setInt(4, 1); 
			pstmt.setInt(5, 1); 
			pstmt.executeUpdate();
			System.out.println("-> [CREATE] Produto '" + nome + "' inserido com sucesso!");
		} catch (SQLException e) {
			System.err.println(e.getMessage());
		}
	}

	public void readProdutos() {
		String sql = "SELECT id_produto, nome, valor FROM Produto";
		System.out.println("\n--- [READ] Lendo tabela Produto ---");
		try (Connection conn = ConexaoDatabase.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
			while (rs.next()) {
				System.out.println("ID: " + rs.getInt("id_produto") + ", Nome: " + rs.getString("nome") + ", Valor: R$ "
						+ rs.getDouble("valor"));
			}
			System.out.println("------------------------------------");
		} catch (SQLException e) {
			System.err.println(e.getMessage());
		}
	}

	public  void updateProdutoValor(int id, double novoValor) {
		String sql = "UPDATE Produto SET valor = ? WHERE id_produto = ?";
		try (Connection conn = ConexaoDatabase.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setDouble(1, novoValor);
			pstmt.setInt(2, id);
			if (pstmt.executeUpdate() > 0)
				System.out.println("-> [UPDATE] Valor do produto ID " + id + " atualizado!");
		} catch (SQLException e) {
			System.err.println(e.getMessage());
		}
	}

	public  void deleteProduto(int id) {
		String sql = "DELETE FROM Produto WHERE id_produto = ?";
		try (Connection conn = ConexaoDatabase.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, id);
			if (pstmt.executeUpdate() > 0)
				System.out.println("-> [DELETE] Produto ID " + id + " deletado!");
		} catch (SQLException e) {
			System.err.println(e.getMessage());
		}
	}

	// --- CRUD para a tabela Fornecedor ---
	public static void createFornecedor(int cnpj, String nome, String telefone, String endereco) {
		String sql = "INSERT INTO Fornecedor(cnpj, nome, telefone, endereco) VALUES(?, ?, ?, ?)";
		try (Connection conn = ConexaoDatabase.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, cnpj);
			pstmt.setString(2, nome);
			pstmt.setString(3, telefone);
			pstmt.setString(4, endereco);
			pstmt.executeUpdate();
			System.out.println("-> [CREATE] Fornecedor '" + nome + "' inserido com sucesso!");
		} catch (SQLException e) {
			System.err.println(e.getMessage());
		}
	}

	public  void readFornecedores() {
		String sql = "SELECT cnpj, nome, telefone FROM Fornecedor";
		System.out.println("\n--- [READ] Lendo tabela Fornecedor ---");
		try (Connection conn = ConexaoDatabase.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
			while (rs.next()) {
				System.out.println("CNPJ: " + rs.getInt("cnpj") + ", Nome: " + rs.getString("nome")+ ", Telefone: " + rs.getString("telefone"));
			}
			System.out.println("------------------------------------");
		} catch (SQLException e) {
			System.err.println(e.getMessage());
		}
	}

	public  void updateFornecedorTelefone(int cnpj, String novoTelefone) {
		String sql = "UPDATE Fornecedor SET telefone = ? WHERE cnpj = ?";
		try (Connection conn = ConexaoDatabase.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, novoTelefone);
			pstmt.setInt(2, cnpj);
			if (pstmt.executeUpdate() > 0)
				System.out.println("-> [UPDATE] Telefone do fornecedor CNPJ " + cnpj + " atualizado!");
		} catch (SQLException e) {
			System.err.println(e.getMessage());
		}
	}

	public  void deleteFornecedor(int cnpj) {
		String sql = "DELETE FROM Fornecedor WHERE cnpj = ?";
		try (Connection conn = ConexaoDatabase.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, cnpj);
			if (pstmt.executeUpdate() > 0)
				System.out.println("-> [DELETE] Fornecedor CNPJ " + cnpj + " deletado!");
		} catch (SQLException e) {
			System.err.println(e.getMessage());
		}
	}

}

