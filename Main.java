import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner s = new Scanner(System.in);
        RoboDAO dao = new RoboDAO();
        ArrayList<Robo> robos = new ArrayList<>();

        try {
            robos = dao.listarTodos();
            System.out.println("Robôs carregados do banco: " + robos.size());
        } catch (Exception e) {
            System.out.println("Não foi possível carregar os robôs: " + e.getMessage());
            s.close();
            return;
        }

        int opt = -1;

        do {
            System.out.println();
            System.out.println("========================================");
            System.out.println(" --ROBÔS MTO LOUCOS(chupa elon musk!)--");
            System.out.println("========================================");
            System.out.println("  0. Sair");
            System.out.println("  1. Cadastrar Robô");
            System.out.println("  2. Consultar Robôs");
            System.out.println("  3. Listar Robôs");
            System.out.println("  4. Porradaria");
            System.out.println("  5. Curar Robô");
            System.out.println("  6. Excluir Robô");
            System.out.println("---------------------------------");
            System.out.println("Digite a operação: ");

            opt = buscarOperacao(s);

            try {
                switch (opt) {
                    case 0:
                        System.out.println("Programa Encerrado!");
                        break;
                    case 1:
                        cadastrarRobo(s, robos, dao);
                        break;
                    case 2:
                        consultarRobo(s, dao);
                        break;
                    case 3:
                        listarRobos(dao);
                        break;
                    case 4:
                        realizarCombate(s, robos, dao);
                        break;
                    case 5:
                        recuperarRobo(s, robos, dao);
                        break;
                    case 6:
                        excluirRobo(s, robos, dao);
                        break;
                    default:
                        System.out.println("Operação inexistente!");
                        break;
                }
            } catch (Exception e) {
                System.out.println("Erro ao acessar o banco de dados: " + e.getMessage());
                recarregarRobos(robos, dao);
            }

        } while (opt != 0);

        s.close();
        Conexao.closeConnect();
    }

    private static void cadastrarRobo(Scanner s, ArrayList<Robo> robos, RoboDAO dao) throws Exception {
        System.out.println("\n--CADASTRAR ROBÔ--");
        System.out.println("Digite o código do robô:");
        int codigo = s.nextInt();

        if (dao.buscarPorCodigo(codigo) != null) {
            System.out.println("Código já cadastrado!");
            return;
        }

        System.out.println("Digite o nome do robô:");
        s.nextLine();
        String nome = s.nextLine();

        System.out.println("Digite o ataque:");
        int ataque = s.nextInt();
        System.out.println("Digite a defesa:");
        int defesa = s.nextInt();

        System.out.println("Selecione o tipo: 1-Ofensivo | 2-Defensivo | 3-Equilibrado");
        int tipo;
        do {
            tipo = buscarOperacao(s);
            if (tipo < 1 || tipo > 3) System.out.println("Escolha 1, 2 ou 3:");
        } while (tipo < 1 || tipo > 3);

        Robo robo;
        switch (tipo) {
            case 1:
                robo = new RoboOfensivo(codigo, nome, ataque, defesa);
                break;
            case 2:
                robo = new RoboDefensivo(codigo, nome, ataque, defesa);
                break;
            default:
                robo = new RoboEquilibrado(codigo, nome, ataque, defesa);
                break;
        }
    
        dao.inserir(robo); // grava no banco
        robos.add(robo);
        System.out.println("Robô cadastrado com sucesso! Tipo: " + robo.getTipo());
    }

    private static void consultarRobo(Scanner s, RoboDAO dao) throws Exception {
        System.out.println("Digite o código do robô:");
        int codigo = s.nextInt();
        Robo robo = dao.buscarPorCodigo(codigo);

        if (robo != null) robo.exibirStatus();
        else System.out.println("Robô não encontrado!");
    }

    private static void listarRobos(RoboDAO dao) throws Exception {
        ArrayList<Robo> robos = dao.listarTodos();
        if (robos.isEmpty()) {
            System.out.println("Nenhum robô cadastrado.");
            return;
        }

        for (Robo robo : robos) {
            robo.exibirRobos();
            System.out.println("---------------------------------");
        }
    }

    private static void realizarCombate(Scanner s, ArrayList<Robo> robos, RoboDAO dao) throws Exception {
        System.out.println("Digite o código do primeiro robô:");
        int codigo1 = s.nextInt();
        System.out.println("Digite o código do segundo robô:");
        int codigo2 = s.nextInt();

        if (codigo1 == codigo2) {
            System.out.println("Os robôs devem ser diferentes!");
            return;
        }

        Robo robo1 = dao.buscarPorCodigo(codigo1);
        Robo robo2 = dao.buscarPorCodigo(codigo2);

        if (robo1 == null || robo2 == null) {
            System.out.println("Um ou ambos os robôs não foram encontrados!");
            return;
        }
        if (robo1.getEnergiaAtual() < 30 || robo2.getEnergiaAtual() < 30) {
            System.out.println("Os dois robôs precisam ter pelo menos 30 de energia!");
            return;
        }

        robo1.registrarCombate();
        robo2.registrarCombate();

        Robo primeiro;
        Robo segundo;
        if (robo1.getPontos() < robo2.getPontos()) {
            primeiro = robo1;
            segundo = robo2;
        } else if (robo2.getPontos() < robo1.getPontos()) {
            primeiro = robo2;
            segundo = robo1;
        } else if (robo1.getCodigo() < robo2.getCodigo()) {
            primeiro = robo1;
            segundo = robo2;
        } else {
            primeiro = robo2;
            segundo = robo1;
        }

        System.out.println(primeiro.getNome() + " VS " + segundo.getNome());
        System.out.println("Primeiro a atacar: " + primeiro.getNome());

        for (int rodada = 1; rodada <= 5; rodada++) {
            System.out.println("\nRODADA " + rodada);
            atacar(primeiro, segundo, rodada);
            if (segundo.estaDerrotado()) break;

            atacar(segundo, primeiro, rodada);
            if (primeiro.estaDerrotado()) break;
        }

        mostrarResultado(robo1, robo2);

        try {
            dao.atualizarDois(robo1, robo2);
            atualizarLista(robos, robo1, robo2);
            System.out.println("Resultado do combate salvo no banco!");
        } catch (Exception e) {
            recarregarRobos(robos, dao);
            throw e;
        }
    }

    private static void atacar(Robo atacante, Robo defensor, int rodada) {
        int dano = atacante.calcularAtaque();
        dano -= defensor.getDefesa();
        if (dano < 5) dano = 5;
        if (rodada % 2 == 0) dano += 5;
        dano = defensor.reduzirDanoRecebido(dano);
        defensor.receberDano(dano);

        System.out.println(atacante.getNome() + " atacou " + defensor.getNome());
        System.out.println("Dano causado: " + dano);
        System.out.println("Energia de " + defensor.getNome() + ": " + defensor.getEnergiaAtual());
    }

    private static void mostrarResultado(Robo robo1, Robo robo2) {
        System.out.println("\nRESULTADO FINAL");
        System.out.println(robo1.getNome() + " - Energia: " + robo1.getEnergiaAtual());
        System.out.println(robo2.getNome() + " - Energia: " + robo2.getEnergiaAtual());

        if (robo1.estaDerrotado()) {
            robo2.registrarVitoria();
            robo1.registrarDerrota();
            System.out.println("Vencedor: " + robo2.getNome());
        } else if (robo2.estaDerrotado()) {
            robo1.registrarVitoria();
            robo2.registrarDerrota();
            System.out.println("Vencedor: " + robo1.getNome());
        } else if (robo1.getEnergiaAtual() > robo2.getEnergiaAtual()) {
            robo1.registrarVitoria();
            robo2.registrarDerrota();
            System.out.println("Vencedor: " + robo1.getNome());
        } else if (robo2.getEnergiaAtual() > robo1.getEnergiaAtual()) {
            robo2.registrarVitoria();
            robo1.registrarDerrota();
            System.out.println("Vencedor: " + robo2.getNome());
        } else {
            robo1.registrarEmpate();
            robo2.registrarEmpate();
            System.out.println("EMPATE!");
        }
    }

    private static void recuperarRobo(Scanner s, ArrayList<Robo> robos, RoboDAO dao) throws Exception {
        System.out.println("Digite o código do robô:");
        int codigo = s.nextInt();
        Robo robo = dao.buscarPorCodigo(codigo);

        if (robo == null) {
            System.out.println("Robô não encontrado!");
            return;
        }

        System.out.println("Digite a quantidade de energia desejada:");
        int quantidade = s.nextInt();
        String erro = robo.validarRecuperacao(quantidade);

        if (erro != null) {
            System.out.println(erro);
            return;
        }

        robo.recuperarEnergia(quantidade);
        try {
            dao.atualizar(robo);
            substituirNaLista(robos, robo);
            System.out.println("Energia recuperada e salva no banco!");
            System.out.println("Energia atual: " + robo.getEnergiaAtual());
            System.out.println("Pontos restantes: " + robo.getPontos());
        } catch (Exception e) {
            recarregarRobos(robos, dao);
            throw e;
        }
    }

    private static void excluirRobo(Scanner s, ArrayList<Robo> robos, RoboDAO dao) throws Exception {
        System.out.println("Digite o código do robô:");
        int codigo = s.nextInt();
        Robo robo = dao.buscarPorCodigo(codigo);

        if (robo == null) {
            System.out.println("Robô não encontrado!");
        } else if (!robo.podeExcluir()) {
            System.out.println("Não é possível excluir: o robô já participou de combate.");
        } else {
            dao.excluir(codigo);
            robos.removeIf(r -> r.getCodigo() == codigo);
            System.out.println("Robô excluído com sucesso!");
        }
    }

    private static void atualizarLista(ArrayList<Robo> robos, Robo robo1, Robo robo2) {
        substituirNaLista(robos, robo1);
        substituirNaLista(robos, robo2);
    }

    private static void substituirNaLista(ArrayList<Robo> robos, Robo atualizado) {
        for (int i = 0; i < robos.size(); i++) {
            if (robos.get(i).getCodigo() == atualizado.getCodigo()) {
                robos.set(i, atualizado);
                return;
            }
        }
        robos.add(atualizado);
    }

    private static void recarregarRobos(ArrayList<Robo> robos, RoboDAO dao) {
        try {
            robos.clear();
            robos.addAll(dao.listarTodos());
            System.out.println("Dados recarregados do banco.");
        } catch (Exception e) {
            System.out.println("Não foi possível recarregar os dados: " + e.getMessage());
        }
    }

    public static int buscarOperacao(Scanner s) {
        int opt = -1;
        do {
            try {
                opt = s.nextInt();
            } catch (InputMismatchException e) {
                s.next();
                System.out.println("Operação inválida! Digite um número.");
                opt = -1;
            }
        } while (opt < 0);
        return opt;
    }
}
