package mundo;

import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.*;
import java.util.function.Predicate;

import bolha.Bolha;
import bolha.Cor;

/**
 * Classe responsável pela gestão das bolhas. Podia estar no Mundo, mas assim
 * promove-se uma maior separaçao de conceitos.
 */
public class Grelha {

    private final int numColunas;
    private int numLinhas;
    private final int raio;
    private final int diametro;
    private final int alturaLinha;

    private Bolha[][] celulas;
    private int fase = 0; // se a linha está encostada à esquerda ou avançada

    /**
     * Cria uma grelha onde colocar as bolhas do jogo
     * 
     * @param linhas  número de linhas
     * @param colunas número de colunas
     * @param raio    o raio de cada bolha a colocar na grelha
     */
    public Grelha(int linhas, int colunas, int raio) {
        numLinhas = linhas;
        numColunas = colunas;
        this.raio = raio;
        diametro = raio * 2;
        alturaLinha = (int) (Math.round(diametro * 0.866));
        celulas = new Bolha[numLinhas][numColunas];
    }

    /**
     * Coloca uma bolha na grelha
     * 
     * @param p posição onde colocar
     * @param b a bolha a colocar
     */
    public void colocarBolha(Point p, Bolha b) {
        celulas[p.y][p.x] = b;
    }

    /**
     * Indica se uma linha está deslocada, isto é, se está afastada da
     * margem esquerda
     * 
     * @param linha a linha a testar
     * @return true se está deslocada
     */
    public boolean deslocada(int linha) {
        return ((linha + fase) & 1) == 1;
    }

    /**
     * Indica se uma coordenada é valida na grelha
     * 
     * @param linha  a linha da coordenada
     * @param coluna a coluna da coordenada
     * @return true, se for válida
     */
    public boolean eValida(int linha, int coluna) {
        return linha >= 0 && linha < numLinhas && coluna >= 0 && coluna < numColunas;
    }

    /**
     * Indica se uma coordenada é valida na grelha
     * 
     * @param p a posição a testar
     * @return true, se for válida
     */
    public boolean valido(Point p) {
        return p.y >= 0 && p.y < numLinhas && p.x >= 0 && p.x < numColunas;
    }

    /**
     * Retorna a posição no écran de uma dada célula
     * 
     * @param p a coordenada da célula
     * @return a posição no écran da célula
     */
    public Point2D.Float posEcran(Point p) {
        return new Point2D.Float(raio + p.x * diametro + (deslocada(p.y) ? raio : 0), raio + p.y * alturaLinha);
    }

    /**
     * Retorna a posição x do écran de uma dada célula
     * 
     * @param linha  a linha da célula
     * @param coluna a coluna da célula
     * @return a posição x do écran da célula
     */
    public double xEcran(int linha, int coluna) {
        return raio + coluna * diametro + (deslocada(linha) ? raio : 0);
    }

    /**
     * Retorna a posição y do écran de uma dada célula
     * 
     * @param linha  a linha da célula
     * @param coluna a coluna da célula
     * @return a posição y do écran da célula
     */
    public double yEcran(int r) {
        return raio + r * alturaLinha;
    }

    /**
     * Retorna o número da primeira linha, contando desde o fundo da grelha, que
     * esteja ocupada, isto é, que tenha pelo menos uma bola
     * 
     * @return o número da primeira linha que esteja ocupada
     */
    public int primeiraLinhaOcupada() {
        for (int lin = numLinhas - 1; lin >= 0; lin--) {
            for (int col = 0; col < numColunas; col++)
                if (celulas[lin][col] != null)
                    return lin;
        }
        return 0;
    }

    /** Retorna quantas linhas estão livres no fundo da grelha */
    public int espacoLivreFundo() {
        return numLinhas - primeiraLinhaOcupada();
    }

    /**
     * Indica as coordenadas das células vizinhas duma celula
     * 
     * @param linha  linha da célula
     * @param coluna coluna da célula
     * @return um array com as coordenadas (linha,coluna) das células vizinhas
     */
    public List<int[]> vizinhos(int linha, int coluna) {
        int a = deslocada(linha) ? 0 : -1;
        int[][] cand = { { linha, coluna - 1 }, { linha, coluna + 1 },
                { linha - 1, coluna + a }, { linha - 1, coluna + a + 1 },
                { linha + 1, coluna + a }, { linha + 1, coluna + a + 1 } };
        List<int[]> v = new ArrayList<>(6);
        for (int[] p : cand)
            if (eValida(p[0], p[1]))
                v.add(p);
        return v;
    }

    /**
     * Indica se uma dada posição colide com alguma célula que tenha uma bolha
     * 
     * @param px a coordenada x da posição
     * @param py a coordenada y da posição
     * @return true, se colide
     */
    public boolean colide(double px, double py) {
        // Provavelmente o diâmetro deveria ser um parâmetro, assim poderiamos suportar
        // projéteis com diâmetros diferentes. Por exemplo, o míssil poderia ser mais
        // largo e assim afetar mais que uma linha/coluna. Fica assim para ser mais
        // simples...
        double lim = diametro * 0.9;
        lim *= lim;
        for (int lin = 0; lin < numLinhas; lin++)
            for (int col = 0; col < numColunas; col++) {
                if (celulas[lin][col] == null)
                    continue;
                double dx = xEcran(lin, col) - px, dy = yEcran(lin) - py;
                if (dx * dx + dy * dy < lim)
                    return true;
            }
        return false;
    }

    /**
     * Retorna um conjunto com as bolhas agrupadas segundo um critério. Normalmente
     * o critério será o de terem a mesma cor, mas poderá ser outro qualquer. Este
     * método usa a pattern Strategy.
     * Só aceita grupos compostos por mais de 3 elementos (o 3 poderia ser
     * um parâmetro, que ficava melhor)
     * 
     * @param pos      a posição de arranque para ver o grupo
     * @param criterio o critério de escolha do grupo
     * @return o conjunto de bolhas que obedece ao critério
     */
    public Set<Bolha> bolhasAgrupadas(Point pos, Predicate<Bolha> criterio) {
        Set<Bolha> uniao = pesquisaGrupo(pos, criterio);
        if (uniao.size() < 3)
            return Set.of();
        return uniao;
    }

    /**
     * Faz a pesquisa real pelas bolhas que obedecem ao critério de agrupamento
     * 
     * @param pos      a posição de arranque para ver o grupo
     * @param criterio o critério de escolha do grupo
     * @return o conjunto de bolhas que obedece ao critério
     */
    private Set<Bolha> pesquisaGrupo(Point pos, Predicate<Bolha> criterio) {
        Set<Bolha> viz = new LinkedHashSet<>(); // conjunto de bolhas vizinhas
        ArrayDeque<Point> fila = new ArrayDeque<>(); // posições a testar
        viz.add(getBolha(pos));
        fila.add(pos);
        while (!fila.isEmpty()) {
            Point p = fila.poll();
            for (Bolha b : bolhasVizinhas(p)) {
                if (b != null && !viz.contains(b) && criterio.test(b)) {
                    viz.add(b);
                    fila.add(b.getPosicaoGrelha());
                }
            }
        }
        return viz;
    }

    /**
     * Retorna uma lista com as bolhas vizinhas de uma dada posição
     * 
     * @param pos a posição central
     * @return uma lista com as bolhas vizinhas da posição
     */
    public List<Bolha> bolhasVizinhas(Point pos) {
        int r = pos.y;
        int a = deslocada(r) ? 0 : -1; // colunas vizinhas nas linhas de cima/baixo: c+a e c+a+1
        Point[] cand = { new Point(pos.x - 1, pos.y), new Point(pos.x + 1, pos.y),
                new Point(pos.x + a, pos.y - 1), new Point(pos.x + a + 1, pos.y - 1),
                new Point(pos.x + a, pos.y + 1), new Point(pos.x + a + 1, pos.y + 1) };

        List<Bolha> v = new ArrayList<>(6);
        for (Point p : cand)
            if (valido(p)) {
                Bolha b = getBolha(p);
                if (b != null)
                    v.add(b);
            }
        return v;
    }

    /**
     * Retorna todas as bolhas da grelha
     * 
     * @return todas as bolhas da grelha
     */
    public List<Bolha> getBolhas() {
        List<Bolha> bolhas = new ArrayList<>();
        for (int lin = 0; lin < numLinhas; lin++)
            for (int col = 0; col < numColunas; col++) {
                Bolha b = celulas[lin][col];
                if (b != null)
                    bolhas.add(b);
            }
        return bolhas;
    }

    /** Indica qual a célula livre mais perto da posição indicada */
    public Point celulaLivre(double px, double py) {
        Point melhor = null;
        double md = Double.MAX_VALUE;
        for (int lin = 0; lin < numLinhas; lin++)
            for (int col = 0; col < numColunas; col++) {
                if (celulas[lin][col] != null)
                    continue;
                boolean ligada = (lin == 0);
                if (!ligada)
                    for (int[] v : vizinhos(lin, col))
                        if (celulas[v[0]][v[1]] != null) {
                            ligada = true;
                            break;
                        }
                if (!ligada)
                    continue;
                double dx = xEcran(lin, col) - px, dy = yEcran(lin) - py;
                double d = dx * dx + dy * dy;
                if (d < md) {
                    md = d;
                    melhor = new Point(col, lin);
                }
            }
        return melhor;
    }

    /**
     * remove uma bolha da grelha
     * 
     * @param b a bolha a remover
     */
    public void removerBolha(Bolha b) {
        Point p = b.getPosicaoGrelha();
        celulas[p.y][p.x] = null;
    }

    /**
     * Remove as bolhas soltas, isto é, aquelas que não estão seguras a nada.
     * 
     * @return quantas cairam
     */
    public int removerSoltas() {
        boolean[][] seguras = new boolean[numLinhas][numColunas];
        ArrayDeque<int[]> fila = new ArrayDeque<>();
        for (int lin = 0; lin < numLinhas; lin++)
            for (int col = 0; col < numColunas; col++) {
                Bolha b = celulas[lin][col];
                if (b != null && (lin == 0 || b.estaFixa())) { // b.getTipo() == Tipo.ANTIGRAVIDADE)) {
                    seguras[lin][col] = true;
                    fila.add(new int[] { lin, col });
                }
            }
        while (!fila.isEmpty()) {
            int[] p = fila.poll();
            for (int[] v : vizinhos(p[0], p[1]))
                if (celulas[v[0]][v[1]] != null && !seguras[v[0]][v[1]]) {
                    seguras[v[0]][v[1]] = true;
                    fila.add(v);
                }
        }
        int n = 0;
        for (int r = 0; r < numLinhas; r++)
            for (int c = 0; c < numColunas; c++)
                if (celulas[r][c] != null && !seguras[r][c]) {
                    Bolha b = celulas[r][c];
                    celulas[r][c] = null;
                    n++;
                    b.cair();
                }
        return n;
    }

    /** indica se a grelha está vazia */
    public boolean estaVazia() {
        for (int r = 0; r < numLinhas; r++)
            for (int c = 0; c < numColunas; c++) {
                Bolha b = celulas[r][c];
                if (b != null && b.getCor() != Cor.SEM_COR)
                    return false;
            }
        return true;
    }

    /** Retorna uma lista com as cores presentes, sem repetições */
    public List<Cor> coresPresentes() {
        EnumSet<Cor> cores = EnumSet.noneOf(Cor.class);
        for (int r = 0; r < numLinhas; r++)
            for (int c = 0; c < numColunas; c++) {
                Bolha b = celulas[r][c];
                if (b == null)
                    continue;
                cores.addAll(b.getCores());
            }
        return new ArrayList<Cor>(cores);
    }

    /** retorna a largura da grelha em pixeis */
    public int largura() {
        return numColunas * diametro + raio;
    }

    /** retorna a altura da grelha em pixeis */
    public int altura() {
        return numLinhas * alturaLinha;
    }

    /** retorna a altura de cada linha */
    public int alturaLinha() {
        return alturaLinha;
    }

    /** retorna o número de linhas da grelha */
    public int numLinhas() {
        return numLinhas;
    }

    /** retorna o número de colunas */
    public int getNumColunas() {
        return numColunas;
    }

    /** remove uma linha no fundo da grelha */
    public void removeLinha() {
        Bolha[][] celOld = celulas;
        numLinhas--;
        celulas = new Bolha[numLinhas][numColunas];
        for (int r = 0; r < numLinhas; r++)
            celulas[r] = celOld[r];
    }

    /** adiciona uma linha ao fundo da grelha */
    public void addLinha() {
        Bolha[][] celOld = celulas;
        celulas = new Bolha[numLinhas + 1][numColunas];
        for (int r = 0; r < numLinhas; r++)
            celulas[r] = celOld[r];
        numLinhas++;
    }

    /**
     * Retorna a bolha numa dada célula da grelha
     * 
     * @param pos a posição da célula
     * @return a bolha nessa posição
     */
    public Bolha getBolha(Point pos) {
        return celulas[pos.y][pos.x];
    }

    /**
     * Retorna a bolha numa dada posição do écran
     * 
     * @param posicao a posição do écran
     * @return a bolha que esteja nessa posiçao do écran, null se não houver nenhuma
     */
    public Bolha getBolhaAt(Point2D.Float posicao) {
        int linha = Math.round(posicao.y / alturaLinha);
        float x = deslocada(linha) ? posicao.x - raio : posicao.x;
        int coluna = Math.round(x / diametro);
        return eValida(linha, coluna) ? celulas[linha][coluna] : null;
    }

    /** retorna o raio das bolhas usadas na grelha */
    public int getRaio() {
        return raio;
    }

    /** retorna o diametro das bolhas usadas na grelha */
    public int getDiametro() {
        return diametro;
    }
}
