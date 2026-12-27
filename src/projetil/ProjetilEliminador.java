package projetil;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;

import bolha.Bolha;
import bolha.Cor;
import mundo.Grelha;
import mundo.Mundo;
import prof.jogos2D.image.ComponenteVisual;

/**
 * PROJÉTIL LIVRE: Eliminador de cor.
 * Faz ricochete como os outros e, quando bate, rebenta TODAS as bolhas
 * da cor da bolha atingida, em toda a grelha (mesmo as que não estão ligadas).
 *
 * É uma CLASSE CONCRETA do padrão Template Method: o movimento com ricochete
 * e a mira vêm da mãe (ProjetilRicochete). Prova que um projétil novo
 * só precisa de escrever o que o torna diferente.
 */
public class ProjetilEliminador extends ProjetilRicochete {

    // A imagem do projétil (desenhada enquanto voa e no lançador)
    private ComponenteVisual imagem;

    /**
     * Cria o projétil eliminador.
     *
     * @param imagem     imagem do projétil
     * @param posicao    posição inicial
     * @param velocidade velocidade de movimento
     * @param m          mundo onde se deslocará
     */
    public ProjetilEliminador(ComponenteVisual imagem, Point2D.Float posicao, double velocidade, Mundo m) {
        super(posicao, velocidade, m);   // a mãe prepara os atributos comuns
        this.imagem = imagem;
    }

    // ===== OPERAÇÕES PRIMITIVAS (os "espaços em branco" da mãe) =====

    /**
     * Quando bate: descobre a cor da bolha atingida e rebenta todas
     * as bolhas dessa cor na grelha.
     *
     * @param pos onde foi a colisão (em pixéis)
     */
    @Override
    protected void ativarEm(Point2D.Float pos) {
        Grelha g = getMundo().getGrelha();

        // 1. qual foi a bolha atingida? (a bolha com cor mais perto do impacto)
        Bolha atingida = bolhaMaisPerto(g, pos);

        // 2. se não houver nenhuma (bateu no teto ou só em rochas), não faz nada
        if (atingida == null)
            return;

        // 3. a cor a eliminar
        Cor cor = atingida.getCor();

        // 4. rebenta todas as bolhas que têm essa cor, em toda a grelha.
        //    getBolhas() devolve uma lista NOVA, por isso não há problema
        //    em as bolhas saírem da grelha enquanto percorremos a lista.
        for (Bolha b : g.getBolhas())
            if (b.temCor(cor))
                b.rebentar();
    }

    /**
     * A mira do eliminador é branca (diferente de todas as cores das bolhas).
     */
    @Override
    protected Color getCorMira() {
        return Color.WHITE;
    }

    // ===== MÉTODO AUXILIAR (só desta classe) =====

    /**
     * Procura a bolha COM COR mais perto do ponto de impacto.
     * As bolhas sem cor (rochas, aparafusadas) são ignoradas.
     *
     * @param g   a grelha
     * @param pos o ponto de impacto (em pixéis)
     * @return a bolha mais perto, ou null se não houver nenhuma
     */
    private Bolha bolhaMaisPerto(Grelha g, Point2D.Float pos) {
        // célula livre onde o projétil "parou"
        Point celula = g.celulaLivre(pos.x, pos.y);

        Bolha maisPerto = null;                // ainda não encontrámos nenhuma
        double menorDist = Double.MAX_VALUE;   // começa com a maior distância possível

        // percorre as bolhas à volta dessa célula
        for (Bolha b : g.bolhasVizinhas(celula)) {
            if (b.getCor() == Cor.SEM_COR)
                continue;   // rocha ou aparafusada: não tem cor, ignora

            // centro desta bolha no ecrã e a distância ao ponto de impacto
            Point2D.Float centro = g.posEcran(b.getPosicaoGrelha());
            double dist = centro.distance(pos);

            // se está mais perto do que a melhor até agora, passa a ser a melhor
            if (dist < menorDist) {
                menorDist = dist;
                maisPerto = b;
            }
        }
        return maisPerto;
    }

    // ===== MÉTODOS DO CONTRATO Projetil QUE A MÃE NÃO ESCREVEU =====

    @Override
    public void desenhar(Graphics2D g) {
        imagem.desenharCentrado(g, getPosicao());
    }

    @Override
    public void desenhar(Graphics2D g, float x, float y) {
        imagem.desenharCentrado(g, (int) x, (int) y);
    }

    /** O eliminador pode ser sempre disparado. */
    @Override
    public boolean eValido() {
        return true;
    }
    
    
	/** PROTOTYPE: copia o projétil com uma imagem própria. */
	@Override
	public ProjetilEliminador clone() {
		ProjetilEliminador copia = (ProjetilEliminador) super.clone();
		copia.imagem = imagem.clone();
		return copia;
	}
}