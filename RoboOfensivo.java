public class RoboOfensivo extends Robo {

    // Robô novo.
    public RoboOfensivo(int codigo, String nome, int ataque, int defesa) {
        super(codigo, nome, ataque, defesa);
    }

    // Robô do banco
    public RoboOfensivo(int codigo, String nome, int ataque, int defesa,
                   int energia, int vitorias, int derrotas, int empates,
                   int pontos, int combates) {
        super(codigo, nome, ataque, defesa, energia, vitorias,
              derrotas, empates, pontos, combates);
    }

    @Override
    public String getTipo() {
        return "Ofensivo";
    }

    @Override
    public int calcularAtaque() {
        return getAtaque() + 5;
    }

}
