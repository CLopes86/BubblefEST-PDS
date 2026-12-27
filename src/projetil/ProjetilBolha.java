package projetil;

import java.awt.Color;          // para devolver a cor da mira
import java.awt.Graphics2D;     // onde se desenha
import java.awt.Point;          // célula da grelha onde a bolha fica
import java.awt.geom.Point2D;   // posição em pixéis
import java.util.List;
import java.util.Set;

import bolha.Bolha;
import mundo.Grelha;
import mundo.Mundo;
import bolha.BolhaNormal;

/**
 * Projétil que, quando bate, coloca uma bolha na grelha e rebenta
 * o grupo dessa cor se tiver 3 ou mais bolhas.
 *
 * É uma CLASSE CONCRETA do padrão Template Method:
 * o movimento, o ricochete e a mira vêm da mãe (ProjetilRicochete);
 * aqui só se escreve o que é próprio desta bolha.
 */
public class ProjetilBolha extends ProjetilRicochete {   // "é filha de" ProjetilRicochete

    // O único atributo próprio: a bolha que vai ficar na grelha
    private Bolha bolha;

    /**
     * Cria um projétil bolha.
     *
     * @param b          a bolha a colocar na grelha no impacto
     * @param posicao    a posição inicial do disparo
     * @param velocidade a velocidade do projétil
     * @param m          o mundo onde o projétil se moverá
     */
    public ProjetilBolha(Bolha b, Point2D.Float posicao, double velocidade, Mundo m) {
        // 1.ª linha OBRIGATÓRIA: a mãe prepara os atributos comuns
        super(posicao, velocidade, m);
        bolha = b;   // depois, a filha guarda o que é só seu
    }

    // ===== OPERAÇÕES PRIMITIVAS (os "espaços em branco" da mãe) =====

    /**
     * O que acontece quando o projétil bate: a bolha fica presa na grelha,
     * rebenta o grupo da mesma cor (se forem 3 ou mais) e avisa as vizinhas.
     * (O controlo do "ativa" está agora no mover() da mãe.)
     *
     * @param pos onde foi a colisão
     */
    @Override
    protected void ativarEm(Point2D.Float pos) {
        Mundo mundo = getMundo();          // pede o mundo à mãe (getter protected)
        Grelha grelha = mundo.getGrelha();

        // procura a célula livre mais perto do impacto e coloca lá a bolha
        Point p = grelha.celulaLivre(pos.x, pos.y);
        mundo.addBolha(p.y, p.x, bolha);   // addBolha recebe (linha, coluna)

        // bolhas à volta da nova bolha
        List<Bolha> impactadas = grelha.bolhasVizinhas(p);

        // grupo de bolhas ligadas que têm a cor da nossa bolha.
        // "b -> b.temCor(...)" é uma LAMBDA (aulas 05/06): o critério de pesquisa
        Set<Bolha> alvos = grelha.bolhasAgrupadas(p, b -> b.temCor(bolha.getCor()));

        // as do grupo vão rebentar, por isso não contam como "só impactadas"
        impactadas.removeAll(alvos);

        // 3 ou mais da mesma cor → rebentam todas
        if (alvos.size() >= 3)
            alvos.forEach(b -> b.rebentar());

        // as restantes vizinhas levaram um impacto (algumas bolhas reagem a isso)
        impactadas.forEach(b -> b.impactada(bolha));
    }

    /**
     * A cor da mira é a cor da bolha que vai ser disparada.
     *
     * @return a cor da bolha, ou null se não houver bolha (a mãe não desenha a mira)
     */
    @Override
    protected Color getCorMira() {
        // "condição ? A : B" → se a condição for verdade dá A, senão dá B
        return bolha == null ? null : bolha.getCor().getColor();
    }

    // ===== MÉTODOS DO CONTRATO Projetil QUE A MÃE NÃO ESCREVEU =====

    @Override
    public void desenhar(Graphics2D g) {
        // a posição está na mãe: pede-a com o getter
        bolha.desenhar(g, getPosicao().x, getPosicao().y);
    }

    @Override
    public void desenhar(Graphics2D g, float x, float y) {
        bolha.desenhar(g, x, y);
    }

    /**
     * O projétil só é válido se a sua cor ainda existir na grelha
     * (não faz sentido disparar uma cor que já desapareceu).
     */
    @Override
    public boolean eValido() {
        return getMundo().getGrelha().coresPresentes().contains(bolha.getCor());
    }
    
    
	/**
	 * PROTOTYPE: copia o projétil com uma bolha NOVA da mesma cor
	 * (cada projétil tem de colocar a sua própria bolha na grelha).
	 */
	@Override
	public ProjetilBolha clone() {
		ProjetilBolha copia = (ProjetilBolha) super.clone();   // a mãe copia o resto
		copia.bolha = new BolhaNormal(bolha.getCor(), bolha.getImagem().clone());
		return copia;
	}
}