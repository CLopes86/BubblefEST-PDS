package bolha;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.Objects;
import java.util.Set;

import efeito.EfeitoCair;
import mundo.Mundo;
import prof.jogos2D.efeito.EfeitoComParticulas;
import prof.jogos2D.image.ComponenteVisual;
import prof.jogos2D.particula.GeradorParticulas;
import prof.jogos2D.particula.MotorParticulas;
import prof.jogos2D.particula.Particula;

/**
 * Representa uma bolha normal isto é, uma bolha que tem apenas uma cor, que
 * pode ser rebentada e cai se nao estiver segura a nada
 */
public class BolhaNormal implements Bolha {
    private Cor cor;

    private ComponenteVisual imagem;
    private Mundo mundo;
    private Point posicaoGrelha;

    /**
     * Cria a bolha
     * 
     * @param cor    a cor que possui
     * @param imagem a imagem que a representa
     */
    public BolhaNormal(Cor cor, ComponenteVisual imagem) {
        this.cor = cor;
        this.imagem = imagem;
    }

    @Override
    public void setPosicao(Mundo m, Point p) {
        mundo = m;
        posicaoGrelha = p;
    }

    @Override
    public boolean estaFixa() {
        return false;
    }

    @Override
    public boolean temCor(Cor c) {
        return cor == c;
    }

    @Override
    public Set<Cor> getCores() {
        return Set.of(cor);
    }

    @Override
    public Cor getCor() {
        return cor;
    }

    @Override
    public void setCor(Cor cor) {
        this.cor = cor;
    }

    @Override
    public void desenhar(Graphics2D g) {
        Point2D.Float ecran = mundo.getGrelha().posEcran(posicaoGrelha);
        desenhar(g, ecran.x, ecran.y);
    }

    @Override
    public Mundo getMundo() {
        return mundo;
    }

    @Override
    public ComponenteVisual getImagem() {
        return imagem;
    }

    @Override
    public void setImagem(ComponenteVisual img) {
        this.imagem = Objects.requireNonNull(img);
    }

    @Override
    public void desenhar(Graphics2D g, float posx, float posy) {
        imagem.desenharCentrado(g, (int) posx, (int) posy);
    }

    @Override
    public Point getPosicaoGrelha() {
        return posicaoGrelha;
    }

    @Override
    public boolean rebentar() {
        mundo.getGrelha().removerBolha(this);
        gerarEfeitoRebentar();
        return true;
    }

    /**
     * Gera o efeito de rebentar a bolha
     */
    private void gerarEfeitoRebentar() {
        int r = mundo.getGrelha().getRaio();
        Point2D.Float pos = mundo.getGrelha().posEcran(posicaoGrelha);
        Particula ps[] = GeradorParticulas.imagemExplodir((BufferedImage) imagem.getSprite(),
                (int) pos.x - r, (int) pos.y - r, 0.5f, 0.5f, 1.0f, 15);
        MotorParticulas particulas = new MotorParticulas(ps, 0.2f, 9);
        particulas.atualizar();
        EfeitoComParticulas fx = new EfeitoComParticulas(particulas);
        mundo.addFx(fx);
    }

    @Override
    public void cair() {
        // vai apenas gerar o efeito de cair
        Point2D.Float pos = mundo.getGrelha().posEcran(posicaoGrelha);
        EfeitoCair fx = new EfeitoCair(this, pos, getMundo().getGrelha().altura());
        mundo.addFx(fx);
    }

    @Override
    public void impactada(Bolha b) {
        // quando leva com uma bolha não tem qualquer efeito
    }
}
