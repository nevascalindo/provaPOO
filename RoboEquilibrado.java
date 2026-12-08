public class RoboEquilibrado extends Robo {

    // Robô novo.
    public RoboEquilibrado(int codigo, String nome, int ataque, int defesa) {
        super(codigo, nome, ataque, defesa);
    }

   // Robô do banco.
    public RoboEquilibrado(int codigo, String nome, int ataque, int defesa,
                   int energia, int vitorias, int derrotas, int empates,
                   int pontos, int combates) {
        super(codigo, nome, ataque, defesa, energia, vitorias,
              derrotas, empates, pontos, combates);
    }

    @Override
    public String getTipo() {
        return "Equilibrado";
    }

}
