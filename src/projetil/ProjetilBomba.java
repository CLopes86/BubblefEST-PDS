package projetil;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import bolha.Bolha;
import mundo.Grelha;
import mundo.Mundo;
import prof.jogos2D.efeito.EfeitoComParticulas;
import prof.jogos2D.image.ComponenteVisual;
import prof.jogos2D.particula.GeradorParticulas;
import prof.jogos2D.particula.MotorParticulas;
import prof.jogos2D.particula.Particula;

/**
 * Projétil bomba: quando bate, explode e rebenta todas as bolhas
 * num raio de 2 células (as vizinhas e as vizinhas das vizinhas).
 *
 * É uma CLASSE CONCRETA do padrão Template Method:
 * o movimento, o ricochete e a mira vêm da mãe (ProjetilRicochete);
 * aqui só se escreve o que é próprio da bomba.
 */
public class ProjetilBomba extends ProjetilRicochete {

    // O único atributo próprio: a imagem (animada) da bomba
    private ComponenteVisual imagem;

    /**
     * Cria o projétil bomba.
     *
     * @param imagem     imagem do projétil
     * @param posicao    posição inicial
     * @param velocidade velocidade de movimento
     * @param m          mundo onde se deslocará
     */
    public ProjetilBomba(ComponenteVisual imagem, Point2D.Float posicao, double velocidade, Mundo m) {
        super(posicao, velocidade, m);   // 1.ª linha: a mãe prepara os atributos comuns
        this.imagem = imagem;
    }

    // ===== OPERAÇÕES PRIMITIVAS =====

    /**
     * O que acontece quando a bomba bate: rebenta todas as bolhas até
     * 2 células de distância e mostra o efeito de explosão.
     *
     * @param pos onde foi a colisão
     */
    @Override
    protected void ativarEm(Point2D.Float pos) {
        Mundo mundo = getMundo();
        Grelha g = mundo.getGrelha();

        // célula onde a bomba "caiu"
        Point p = g.celulaLivre(pos.x, pos.y);

        // RAIO 1: as vizinhas diretas
        List<Bolha> vizinhos1 = g.bolhasVizinhas(p);

        // RAIO 2: as vizinhas + as vizinhas de cada vizinha.
        // Usa-se um Set (conjunto) porque não aceita repetidos:
        // uma bolha vizinha de duas vizinhas só entra uma vez.
        Set<Bolha> vizinhos2 = new HashSet<>(vizinhos1);
        for (Bolha b : vizinhos1)
            vizinhos2.addAll(g.bolhasVizinhas(b.getPosicaoGrelha()));

        // rebenta todas (de qualquer cor)
        for (Bolha b : vizinhos2)
            b.rebentar();

        // efeito visual: a imagem da bomba "parte-se" em partículas
        int r = g.getRaio();
        Particula ps[] = GeradorParticulas.imagemExplodir((BufferedImage) imagem.getSprite(),
                (int) pos.x - r, (int) pos.y - r, 0.5f, 0.5f, 3.0f, 15);
        MotorParticulas particulas = new MotorParticulas(ps, 0.2f, 9);
        particulas.atualizar();
        mundo.addFx(new EfeitoComParticulas(particulas));
    }

    /**
     * A mira da bomba é sempre cinzenta clara.
     *
     * @return a cor cinzenta clara
     */
    @Override
    protected Color getCorMira() {
        return Color.LIGHT_GRAY;
    }

    // ===== MÉTODOS DO CONTRATO Projetil QUE A MÃE NÃO ESCREVEU =====

    @Override
    public void desenhar(Graphics2D g) {
        imagem.desenharCentrado(g, getPosicao());   // a posição vem da mãe
    }

    @Override
    public void desenhar(Graphics2D g, float x, float y) {
        imagem.desenharCentrado(g, (int) x, (int) y);
    }

    /** A bomba pode ser sempre disparada (não depende de cores). */
    @Override
    public boolean eValido() {
        return true;
    }
    
    
	/**
	 * PROTOTYPE: copia o projétil com uma imagem própria
	 * (para as animações não serem partilhadas).
	 */
	@Override
	public ProjetilBomba clone() {
		ProjetilBomba copia = (ProjetilBomba) super.clone();
		copia.imagem = imagem.clone();
		return copia;
	}
}