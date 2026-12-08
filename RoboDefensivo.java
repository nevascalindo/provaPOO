public class RoboDefensivo extends Robo {

    // Robô novo.
    public RoboDefensivo(int codigo, String nome, int ataque, int defesa) {
        super(codigo, nome, ataque, defesa);
    }

    // Robô do banco
    public RoboDefensivo(int codigo, String nome, int ataque, int defesa,
                   int energia, int vitorias, int derrotas, int empates,
                   int pontos, int combates) {
        super(codigo, nome, ataque, defesa, energia, vitorias,
              derrotas, empates, pontos, combates);
    }

    @Override
    public String getTipo() {
        return "Defensivo";
    }

    @Override
    public int reduzirDanoRecebido(int dano) {
        return Math.max(2, dano - 3);
    }

}
