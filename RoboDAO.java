import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class RoboDAO {

    public void inserir(Robo robo) throws Exception {
        String sql = "INSERT INTO robo " +
            "(codigo, nome, ataque, defesa, energia, vitorias, derrotas, " +
            "empates, pontos, combates, tipo) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = Conexao.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            preencherStatement(stmt, robo);
            stmt.executeUpdate();
        }
    }

    public ArrayList<Robo> listarTodos() throws Exception {
        ArrayList<Robo> robos = new ArrayList<>();
        String sql = "SELECT * FROM robo ORDER BY codigo";

        Connection conn = Conexao.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                int codigo = rs.getInt("codigo");
                String nome = rs.getString("nome");
                int ataque = rs.getInt("ataque");
                int defesa = rs.getInt("defesa");
                int energia = rs.getInt("energia");
                int vitorias = rs.getInt("vitorias");
                int derrotas = rs.getInt("derrotas");
                int empates = rs.getInt("empates");
                int pontos = rs.getInt("pontos");
                int combates = rs.getInt("combates");
                String tipo = rs.getString("tipo");

                Robo robo;
                switch (tipo) {
                    case "Ofensivo":
                        robo = new RoboOfensivo(codigo, nome, ataque, defesa,
                            energia, vitorias, derrotas, empates, pontos, combates);
                        break;
                    case "Defensivo":
                        robo = new RoboDefensivo(codigo, nome, ataque, defesa,
                            energia, vitorias, derrotas, empates, pontos, combates);
                        break;
                    case "Equilibrado":
                        robo = new RoboEquilibrado(codigo, nome, ataque, defesa,
                            energia, vitorias, derrotas, empates, pontos, combates);
                        break;
                    default:
                        throw new SQLException("Tipo de robô desconhecido: " + tipo);
                }

                robos.add(robo);
            }
        }

        return robos;
    }

    public Robo buscarPorCodigo(int codigo) throws Exception {
        String sql = "SELECT * FROM robo WHERE codigo = ?";

        Connection conn = Conexao.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, codigo);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return reconstruirRobo(rs);
                }
            }
        }

        return null;
    }

    public void atualizar(Robo robo) throws Exception {
        String sql = "UPDATE robo SET nome = ?, ataque = ?, defesa = ?, " +
            "energia = ?, vitorias = ?, derrotas = ?, empates = ?, pontos = ?, " +
            "combates = ?, tipo = ? WHERE codigo = ?";

        Connection conn = Conexao.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            preencherUpdate(stmt, robo);
            int linhas = stmt.executeUpdate();

            if (linhas != 1) {
                throw new SQLException("Não foi possível atualizar o robô " + robo.getCodigo());
            }
        }
    }

    public void atualizarDois(Robo robo1, Robo robo2) throws Exception {
        Connection conn = Conexao.getConnection();
        boolean autoCommitOriginal = conn.getAutoCommit();

        try {
            conn.setAutoCommit(false);

            atualizarNaTransacao(conn, robo1);
            atualizarNaTransacao(conn, robo2);

            conn.commit();
        } catch (Exception e) {
            try {
                conn.rollback();
            } catch (SQLException erroRollback) {
                e.addSuppressed(erroRollback);
            }
            throw e;
        } finally {
            try {
                conn.setAutoCommit(autoCommitOriginal);
            } catch (SQLException e) {
                System.out.println("[LOG] Não foi possível restaurar autoCommit: " + e.getMessage());
            }
        }
    }

    private void atualizarNaTransacao(Connection conn, Robo robo) throws SQLException {
        String sql = "UPDATE robo SET nome = ?, ataque = ?, defesa = ?, " +
            "energia = ?, vitorias = ?, derrotas = ?, empates = ?, pontos = ?, " +
            "combates = ?, tipo = ? WHERE codigo = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            preencherUpdate(stmt, robo);
            int linhas = stmt.executeUpdate();

            if (linhas != 1) {
                throw new SQLException("Falha ao atualizar o robô " + robo.getCodigo());
            }
        }
    }

    public void excluir(int codigo) throws Exception {
        String sql = "DELETE FROM robo WHERE codigo = ?";

        Connection conn = Conexao.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, codigo);
            int linhas = stmt.executeUpdate();

            if (linhas != 1) {
                throw new SQLException("Robô não encontrado para exclusão.");
            }
        }
    }

    private void preencherStatement(PreparedStatement stmt, Robo robo) throws SQLException {
        stmt.setInt(1, robo.getCodigo());
        stmt.setString(2, robo.getNome());
        stmt.setInt(3, robo.getAtaque());
        stmt.setInt(4, robo.getDefesa());
        stmt.setInt(5, robo.getEnergiaAtual());
        stmt.setInt(6, robo.getVitorias());
        stmt.setInt(7, robo.getDerrotas());
        stmt.setInt(8, robo.getEmpates());
        stmt.setInt(9, robo.getPontos());
        stmt.setInt(10, robo.getCombates());
        stmt.setString(11, robo.getTipo());
    }

    private void preencherUpdate(PreparedStatement stmt, Robo robo) throws SQLException {
        stmt.setString(1, robo.getNome());
        stmt.setInt(2, robo.getAtaque());
        stmt.setInt(3, robo.getDefesa());
        stmt.setInt(4, robo.getEnergiaAtual());
        stmt.setInt(5, robo.getVitorias());
        stmt.setInt(6, robo.getDerrotas());
        stmt.setInt(7, robo.getEmpates());
        stmt.setInt(8, robo.getPontos());
        stmt.setInt(9, robo.getCombates());
        stmt.setString(10, robo.getTipo());
        stmt.setInt(11, robo.getCodigo());
    }

    private Robo reconstruirRobo(ResultSet rs) throws SQLException {
        int codigo = rs.getInt("codigo");
        String nome = rs.getString("nome");
        int ataque = rs.getInt("ataque");
        int defesa = rs.getInt("defesa");
        int energia = rs.getInt("energia");
        int vitorias = rs.getInt("vitorias");
        int derrotas = rs.getInt("derrotas");
        int empates = rs.getInt("empates");
        int pontos = rs.getInt("pontos");
        int combates = rs.getInt("combates");
        String tipo = rs.getString("tipo");

        switch (tipo) {
            case "Ofensivo":
                return new RoboOfensivo(codigo, nome, ataque, defesa,
                    energia, vitorias, derrotas, empates, pontos, combates);
            case "Defensivo":
                return new RoboDefensivo(codigo, nome, ataque, defesa,
                    energia, vitorias, derrotas, empates, pontos, combates);
            case "Equilibrado":
                return new RoboEquilibrado(codigo, nome, ataque, defesa,
                    energia, vitorias, derrotas, empates, pontos, combates);
            default:
                throw new SQLException("Tipo de robô desconhecido: " + tipo);
        }
    }
}
