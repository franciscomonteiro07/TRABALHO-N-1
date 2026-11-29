// ---------- Constantes da variante do grupo ----------
static final double PESO_P1 = 0.40;
static final double PESO_P2 = 0.40;
static final double PESO_TRAB = 0.20;
static final double NOTA_MINIMA = 7.0;
static final double NOTA_APROVACAO = 10.0;


// ---------- Dimensões ----------
static final int MAX_ALUNOS = 50;
static final int NUM_DISC = 4;
static final int NUM_AVAL = 3; // 0 = P1, 1 = P2, 2 = Trabalho
static final String[] NOMES_AVAL = {"Prova 1 (P1)", "Prova 2 (P2)", "Trabalho"};

// ---------- Dados (arrays) ----------
static String[] disciplinas = {"Linguagem de Programação", "Redes de Computadores", "Electrónica", "MCSI"};
static String[] siglasDisc = {"Ling. Prog.", "Redes Comp.", "Electrónica", "MCSI"}; // cabeçalho da pauta
static String[] alunos = new String[MAX_ALUNOS];
static double[][][] notas = new double[MAX_ALUNOS][NUM_DISC][NUM_AVAL]; // matriz 3D
static double[][] medias = new double[MAX_ALUNOS][NUM_DISC];            // média por disciplina
static double[] mediaFinal = new double[MAX_ALUNOS];                    // média das 4 disciplinas
static int numAlunos = 0;

static Scanner sc = new Scanner(System.in);

// =====================================================================
//                         LEITURA E VALIDAÇÃO
// =====================================================================

/** Lê um inteiro dentro de [min, max]; repete até ser válido. */
static int lerInteiro(String msg, int min, int max) {
    while (true) {
        IO.print(msg);
        String linha = sc.nextLine().trim();
        if (linha.matches("\\d{1,4}")) {
            int v = Integer.parseInt(linha);
            if (v >= min && v <= max) {
                return v;
            }
        }
        IO.println("  Erro:Introduza um número inteiro entre " + min + " e " + max + ".");
    }
}

/**
 * Lê um nome: apenas letras (com acentos), espaços, hífen e apóstrofo.
 * Não aceita números, símbolos, texto vazio nem nomes repetidos.
 */
static String lerNome(String msg) {
    while (true) {
        IO.print(msg);
        String nome = sc.nextLine().trim().replaceAll("\\s+", " ");

        if (nome.isEmpty()) {
            IO.println("  Erro: O nome não pode estar vazio.");
        } else if (nome.length() < 2) {
            IO.println("  Erro: O nome deve ter pelo menos 2 letras.");
        } else if (!nome.matches("\\p{L}+([ '\\-]\\p{L}+)*")) {
            IO.println("  Erro: O nome só pode conter letras (sem números nem símbolos).");
        } else if (existeAluno(nome)) {
            IO.println("  Erro: Já existe um aluno com esse nome.");
        } else {
            return nome;
        }
    }
}

/** Lê uma nota (inteira ou decimal, com ponto ou vírgula) entre 0 e 20. */
static double lerNota(String msg) {
    while (true) {
        IO.print(msg);
        String linha = sc.nextLine().trim();
        // só dígitos, com parte decimal opcional (nada de letras, "NaN", "1e5", etc.)
        if (linha.matches("\\d{1,2}([.,]\\d+)?")) {
            double v = Double.parseDouble(linha.replace(',', '.'));
            if (v >= 0 && v <= 20) {
                return v;
            }
        }
        IO.println("  Erro: Nota inválida. Introduza um número entre 0 e 20 (ex.: 14 ou 14.5).");
    }
}

/** Lê S/N. */
static boolean lerSimNao(String msg) {
    while (true) {
        IO.print(msg);
        String r = sc.nextLine().trim().toLowerCase();
        if (r.equals("s") || r.equals("sim")) {
            return true;
        }
        if (r.equals("n") || r.equals("nao") || r.equals("não")) {
            return false;
        }
        IO.println("  [Erro] Responda com S ou N.");
    }
}

// =====================================================================
//                              CÁLCULOS
// =====================================================================

/** Média ponderada de uma disciplina (pesos da variante do grupo). */
static double media(double p1, double p2, double trab) {
    return p1 * PESO_P1 + p2 * PESO_P2 + trab * PESO_TRAB;
}

/** Situação do aluno numa disciplina, a partir da média. */
static String estado(double media) {
    if (media >= NOTA_APROVACAO) {
        return "Aprovado";
    } else if (media >= NOTA_MINIMA) {
        return "Recurso";
    } else {
        return "Reprovado";
    }
}

/** Recalcula todas as médias por disciplina e a média final de cada aluno. */
static void calcularMedias() {
    for (int a = 0; a < numAlunos; a++) {
        double soma = 0;
        for (int d = 0; d < NUM_DISC; d++) {
            medias[a][d] = media(notas[a][d][0], notas[a][d][1], notas[a][d][2]);
            soma += medias[a][d];
        }
        mediaFinal[a] = soma / NUM_DISC;
    }
}

/** Média da turma numa disciplina. */
static double mediaDisciplina(int d) {
    double soma = 0;
    for (int a = 0; a < numAlunos; a++) {
        soma += medias[a][d];
    }
    return soma / numAlunos;
}

/** Conta alunos com determinada situação numa disciplina. */
static int contarEstado(int d, String situacao) {
    int c = 0;
    for (int a = 0; a < numAlunos; a++) {
        if (estado(medias[a][d]).equals(situacao)) {
            c++;
        }
    }
    return c;
}

/** Taxa de aprovação (%) numa disciplina. */
static double taxaAprovacao(int d) {
    return contarEstado(d, "Aprovado") * 100.0 / numAlunos;
}

/** Devolve os índices dos alunos ordenados pela média final (maior primeiro). Selection Sort. */
static int[] ranking() {
    int[] ordem = new int[numAlunos];
    for (int i = 0; i < numAlunos; i++) {
        ordem[i] = i;
    }
    for (int i = 0; i < numAlunos - 1; i++) {
        int maior = i;
        for (int j = i + 1; j < numAlunos; j++) {
            if (mediaFinal[ordem[j]] > mediaFinal[ordem[maior]]) {
                maior = j;
            }
        }
        int tmp = ordem[i];
        ordem[i] = ordem[maior];
        ordem[maior] = tmp;
    }
    return ordem;
}

/** Disciplina mais crítica: menor média da turma (desempate: menor taxa de aprovação). */
static int disciplinaMaisCritica() {
    int pior = 0;
    for (int d = 1; d < NUM_DISC; d++) {
        double m = mediaDisciplina(d);
        double mPior = mediaDisciplina(pior);
        if (m < mPior || (m == mPior && taxaAprovacao(d) < taxaAprovacao(pior))) {
            pior = d;
        }
    }
    return pior;
}

/** Índice do melhor aluno numa disciplina. */
static int melhorAluno(int d) {
    int melhor = 0;
    for (int a = 1; a < numAlunos; a++) {
        if (medias[a][d] > medias[melhor][d]) {
            melhor = a;
        }
    }
    return melhor;
}

static boolean existeAluno(String nome) {
    for (int a = 0; a < numAlunos; a++) {
        if (alunos[a].equalsIgnoreCase(nome)) {
            return true;
        }
    }
    return false;
}

// =====================================================================
//                              FUNCIONALIDADES
// =====================================================================

/** Pede as 3 avaliações (P1, P2,Trabalho) de um aluno numa disciplina. */
static void lerNotasDisciplina(int aluno, int disc) {
    IO.println("\n--- " + disciplinas[disc] + " ---");
    for (int i = 0; i < NUM_AVAL; i++) {
        notas[aluno][disc][i] = lerNota("  " + NOMES_AVAL[i] + " (0-20): ");
    }
}

/** Cadastra um novo aluno com as notas das 4 disciplinas. */
static void cadastrarAluno() {
    if (numAlunos >= MAX_ALUNOS) {
        IO.println("[Aviso] Limite de " + MAX_ALUNOS + " alunos atingido.");
        return;
    }
    IO.println("\n===== CADASTRAR ALUNO =====");
    String nome = lerNome("Nome do aluno: ");
    alunos[numAlunos] = nome;
    for (int d = 0; d < NUM_DISC; d++) {
        lerNotasDisciplina(numAlunos, d);
    }
    numAlunos++;
    calcularMedias();
    IO.println("\nAluno \"" + nome + "\" cadastrado com sucesso! Total: " + numAlunos);
    if (numAlunos < 6) {
        IO.println("[Nota] O enunciado pede pelo menos 6 alunos (faltam " + (6 - numAlunos) + ").");
    }
}

/** Altera as notas de um aluno numa disciplina. */
static void alterarNotas() {
    if (!temAlunos()) {
        return;
    }
    IO.println("\n===== ALTERAR NOTAS =====");
    for (int a = 0; a < numAlunos; a++) {
        IO.println("  " + (a + 1) + ". " + alunos[a]);
    }
    int a = lerInteiro("Número do aluno: ", 1, numAlunos) - 1;

    for (int d = 0; d < NUM_DISC; d++) {
        IO.println("  " + (d + 1) + ". " + disciplinas[d]);
    }
    int d = lerInteiro("Número da disciplina: ", 1, NUM_DISC) - 1;

    lerNotasDisciplina(a, d);
    calcularMedias();
    IO.println("Notas atualizadas para " + alunos[a] + " a " + disciplinas[d] + ".");
}

/** Mostra a pauta: média e situação de cada aluno em cada disciplina. */
static void mostrarPauta() {
    if (!temAlunos()) {
        return;
    }
    calcularMedias();
    IO.println("\n===== PAUTA (ordem alfabética) =====");
    System.out.printf("%-3s %-22s", "Nº", "Nome");
    for (int d = 0; d < NUM_DISC; d++) {
        System.out.printf(" %-14s", cortar(siglasDisc[d], 13));
    }
    IO.println(" Média final");

    int[] ordem = ordemAlfabetica();
    for (int i = 0; i < numAlunos; i++) {
        int a = ordem[i];
        System.out.printf("%-3d %-22s", a + 1, cortar(alunos[a], 21));
        for (int d = 0; d < NUM_DISC; d++) {
            String celula = String.format("%.2f (%s)", medias[a][d], sigla(estado(medias[a][d])));
            System.out.printf(" %-14s", celula);
        }
        System.out.printf(" %.2f%n", mediaFinal[a]);
    }
    IO.println("Legenda: Apr = Aprovado | Rec = Recurso | Rep = Reprovado");
}

/** Mostra média da turma e taxa de aprovação por disciplina. */
static void mostrarEstatisticas() {
    if (!temAlunos()) {
        return;
    }
    calcularMedias();
    IO.println("\n===== MÉDIA E TAXA DE APROVAÇÃO POR DISCIPLINA =====");
    for (int d = 0; d < NUM_DISC; d++) {
        System.out.printf("%-26s média: %5.2f | aprovação: %6.2f%% (Apr: %d, Rec: %d, Rep: %d)%n",
                disciplinas[d], mediaDisciplina(d), taxaAprovacao(d),
                contarEstado(d, "Aprovado"), contarEstado(d, "Recurso"), contarEstado(d, "Reprovado"));
    }
}

/** Mostra o ‘ranking’ dos alunos pela média final. */
static void mostrarRanking() {
    if (!temAlunos()) {
        return;
    }
    calcularMedias();
    int[] ordem = ranking();
    IO.println("\n===== RANKING POR MÉDIA FINAL =====");
    for (int i = 0; i < numAlunos; i++) {
        int a = ordem[i];
        System.out.printf("%2dº  %-20s %.2f%n", i + 1, alunos[a], mediaFinal[a]);
    }
}

/** Mostra a disciplina mais crítica e o melhor aluno de cada disciplina. */
static void mostrarCriticaEMelhores() {
    if (!temAlunos()) {
        return;
    }
    calcularMedias();
    int critica = disciplinaMaisCritica();
    IO.println("\n===== DISCIPLINA MAIS CRÍTICA =====");
    System.out.printf("%s (média da turma: %.2f | taxa de aprovação: %.2f%%)%n",
            disciplinas[critica], mediaDisciplina(critica), taxaAprovacao(critica));

    IO.println("\n===== MELHOR ALUNO POR DISCIPLINA =====");
    for (int d = 0; d < NUM_DISC; d++) {
        int m = melhorAluno(d);
        System.out.printf("%-26s -> %s (%.2f)%n", disciplinas[d], alunos[m], medias[m][d]);
    }
}

/** Carrega 6 alunos de teste (útil para demonstração e para o relatório). */
static void carregarDadosTeste() {
    if (numAlunos > 0 && !lerSimNao("Isto substitui os alunos actuais. Continuar? (S/N): ")) {
        return;
    }
    String[] nomes = {"Gabriel Bulenvo", "Luísa Joaquim", "Francisco Monteiro", "Alfredo Dias", "Ngonga João", "Fábio Sampaio"};
    double[][][] teste = {
            {{15, 14, 16}, {17, 16, 18}, {13, 15, 14}, {16, 15, 17}},
            {{10, 9, 12}, {11, 10, 13}, {8, 9, 10}, {12, 11, 12}},
            {{6, 5, 8}, {7, 6, 9}, {5, 4, 6}, {8, 7, 9}},
            {{12, 13, 11}, {14, 12, 15}, {11, 10, 12}, {13, 14, 12}},
            {{18, 17, 19}, {19, 18, 20}, {16, 17, 18}, {17, 18, 19}},
            {{8, 7, 9}, {9, 8, 10}, {7, 6, 8}, {6, 7, 8}}
    };
    numAlunos = nomes.length;
    for (int a = 0; a < numAlunos; a++) {
        alunos[a] = nomes[a];
        for (int d = 0; d < NUM_DISC; d++) {
            for (int i = 0; i < NUM_AVAL; i++) {
                notas[a][d][i] = teste[a][d][i];
            }
        }
    }
    calcularMedias();
    IO.println("Dados de teste carregados (" + numAlunos + " alunos).");
}

// =====================================================================
//                              AUXILIARES
// =====================================================================

static boolean temAlunos() {
    if (numAlunos == 0) {
        IO.println("\n[Aviso] Ainda não há alunos cadastrados. Use a opção 1 (ou 7 para dados de teste).");
        return false;
    }
    return true;
}

/** Remove acentos para comparar nomes corretamente (ex.: "Álvaro" fica antes de "Bruno"). */
static String semAcentos(String texto) {
    return Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
}

/** Devolve os índices dos alunos por ordem alfabética do nome. Selection Sort feito à mão. */
static int[] ordemAlfabetica() {
    int[] ordem = new int[numAlunos];
    for (int i = 0; i < numAlunos; i++) {
        ordem[i] = i;
    }
    for (int i = 0; i < numAlunos - 1; i++) {
        int menor = i;
        for (int j = i + 1; j < numAlunos; j++) {
            String nomeJ = semAcentos(alunos[ordem[j]]);
            String nomeMenor = semAcentos(alunos[ordem[menor]]);
            if (nomeJ.compareToIgnoreCase(nomeMenor) < 0) {
                menor = j;
            }
        }
        int tmp = ordem[i];
        ordem[i] = ordem[menor];
        ordem[menor] = tmp;
    }
    return ordem;
}

/** Espera que o utilizador prima ENTER (para dar tempo de ler o resultado antes de limpar). */
static void pausar() {
    IO.print("\nPrima ENTER para continuar...");
    sc.nextLine();
}

static String sigla(String situacao) {
    return situacao.substring(0, 3); // Apr, Rec ou Rep
}

static String cortar(String texto, int max) {
    return texto.length() <= max ? texto : texto.substring(0, max);
}

static void mostrarMenu() {
    IO.println("\n========== GESTÃO DE PAUTAS ==========");
    IO.println("Variante (grupo 2): pesos 40/40/20 | nota mínima 7");
    IO.println("Alunos cadastrados: " + numAlunos);
    IO.println("--------------------------------------");
    IO.println("1. Cadastrar aluno");
    IO.println("2. Mostrar pauta (médias e situação)");
    IO.println("3. Média e taxa de aprovação por disciplina");
    IO.println("4. Ranking dos alunos");
    IO.println("5. Disciplina mais crítica e melhor aluno por disciplina");
    IO.println("6. Alterar notas de um aluno");
    IO.println("7. Carregar dados de teste (6 alunos)");
    IO.println("0. Sair");
}

// =====================================================================
//                                MAIN
// =====================================================================

void main() {
    int opcao;
    do {
        mostrarMenu();
        opcao = lerInteiro("Opção: ", 0, 7);
        switch (opcao) {
            case 1:
                cadastrarAluno();
                break;
            case 2:
                mostrarPauta();
                break;
            case 3:
                mostrarEstatisticas();
                break;
            case 4:
                mostrarRanking();
                break;
            case 5:
                mostrarCriticaEMelhores();
                break;
            case 6:
                alterarNotas();
                break;
            case 7:
                carregarDadosTeste();
                break;
            case 0:
                IO.println("A terminar o programa. Até logo!");
                break;
            default:
                break;
        }
        if (opcao != 0) {
            pausar();      // dá tempo de ler o resultado antes de voltar ao menu
        }
    } while (opcao != 0);
    sc.close();
}