package projetil;

import java.awt.geom.Point2D;      // posição com casas decimais (x, y em float)
import java.awt.Color;        // a cor dos pontinhos da mira
import java.awt.Graphics2D;   // onde se desenha
import java.awt.Point;        // a posição de partida da mira

import mundo.Mundo;                 // o mundo onde o projétil se move
import prof.jogos2D.util.Vector2D;  // vetor de direção (biblioteca do professor)

/**
 * Projétil que se move em linha reta e faz RICOCHETE nas paredes laterais,
 * até bater numa bolha ou no teto. Nesse momento "ativa-se".
 *
 * É a CLASSE ABSTRATA do padrão Template Method (aula 10):
 * - guarda o código que era IGUAL no ProjetilBolha e no ProjetilBomba
 *   (atributos, disparar, mover, desenharMira);
 * - deixa para as filhas só o que MUDA (o que acontece no impacto e a cor da mira).
 *
 * É abstrata porque está incompleta: não se pode fazer "new ProjetilRicochete".
 */


public abstract class ProjetilRicochete implements Projetil, Cloneable {
	
	private Point2D.Float posicao;
	private Mundo mundo;
	private Vector2D direcao;
	private double velocidade;
	private boolean ativa = true;
	private float imprimirAt = 2f;
	private int raio;
	
	 /**
     * CONSTRUTOR comum a todos os projéteis com ricochete.
     * (As filhas chamam-no com "super(...)" no seu próprio construtor.)
     *
     * @param posicao    a posição inicial
     * @param velocidade a velocidade do projétil
     * @param m          o mundo onde o projétil se vai mover
     */
	public ProjetilRicochete(Point2D.Float posicao, double velocidade, Mundo m) {
		this.posicao = posicao;
		this.mundo = m;
		this.velocidade = velocidade;
		raio = (int) (mundo.getGrelha().getRaio() * 0.5);
	}
	
	
	 /**
     * Dispara o projétil a partir de uma posição, numa dada direção.
     * Era igual nos dois projéteis.
     *
     * @param pos posição do disparo
     * @param dir direção do movimento inicial
     */
    @Override
    public void disparar(Point2D.Float pos, Vector2D dir) {
    	posicao = pos;
    	direcao = dir.clone();
    	direcao.normalizar();
    }
    
 // ===== MÉTODO-MODELO 1: mover =====

    /**
     * MÉTODO-MODELO (template method): o esqueleto do movimento.
     * Anda, faz ricochete nas paredes laterais e, quando bate numa bolha
     * ou no teto, chama ativarEm(): o passo que cada filha escreve à sua maneira.
     *
     * É "final" para que nenhuma filha possa alterar este esqueleto.
     *
     * @return true se o projétil se moveu, false se bateu (ficou inativo)
     */
    @Override
    public final boolean mover() {
        // Se ninguém chamou disparar(), não há direção: é um erro de quem usa a classe
        if (direcao == null)
            throw new IllegalStateException("Não tem direção atribuída, já foi disparado?");

        // Divide o movimento em 4 sub-passos pequenos.
        // Assim um projétil rápido não "salta por cima" de uma bolha.
        int passos = 4;
        for (int i = 0; i < passos; i++) {

            // 1. Anda um bocadinho (velocidade a dividir pelos sub-passos)
            posicao.x += velocidade * direcao.x / passos;
            posicao.y += velocidade * direcao.y / passos;

            // 2. Ricochete na parede da ESQUERDA: encosta à parede e inverte a direção em x
            if (posicao.x < raio) {
                posicao.x = raio;
                direcao.x = -direcao.x;
            }
            // Ricochete na parede da DIREITA: o mesmo, do outro lado
            else if (posicao.x > mundo.getGrelha().largura() - raio) {
                posicao.x = mundo.getGrelha().largura() - raio;
                direcao.x = -direcao.x;
            }

            // 3. Bateu no TETO (y pequeno) ou numa BOLHA? Então ativa-se.
            if (posicao.y <= raio || mundo.getGrelha().colide(posicao.x, posicao.y)) {
                // Esta parte era repetida no início e no fim de cada ativarEm().
                // Agora está aqui, uma só vez: só se ativa se ainda estiver ativo.
                if (ativa) {
                    ativarEm(posicao);   // ← PASSO QUE MUDA: cada filha faz o seu
                    ativa = false;       // marca como já ativado
                }
                return false;            // parou: o projétil sai de cena
            }
        }
        return true;   // andou sem bater em nada: continua no próximo ciclo
    }

    /**
     * OPERAÇÃO PRIMITIVA (o "espaço em branco" do método-modelo):
     * o que acontece quando o projétil bate. Cada filha escreve o seu:
     * - ProjetilBolha: prende a bolha na grelha e rebenta os grupos
     * - ProjetilBomba: explode e rebenta tudo num raio de 2 células
     *
     * @param pos onde foi a colisão
     */
    protected abstract void ativarEm(Point2D.Float pos);
    
    // ===== MÉTODO-MODELO 2: desenharMira =====

    /**
     * MÉTODO-MODELO (template method): desenha a trajetória que o projétil
     * faria (com ricochete), para ajudar o jogador a apontar.
     * O único passo que muda é a COR, pedida às filhas com getCorMira().
     *
     * É "final" para que nenhuma filha possa alterar este esqueleto.
     *
     * @param g   onde desenhar
     * @param p   a posição de partida
     * @param dir a direção inicial
     */
    @Override
    public final void desenharMira(Graphics2D g, Point p, Vector2D dir) {
        // PASSO QUE MUDA: pergunta a cor à filha
        Color cor = getCorMira();
        // se a filha não tiver cor (ex.: a bolha ainda não existe), não desenha nada
        if (cor == null)
            return;
        g.setColor(cor);

        // Simulação da trajetória: parte de p e anda de 6 em 6 pixéis na direção dir
        double x = p.x, y = p.y, vx = dir.x * 6, vy = dir.y * 6;

        boolean last = false;   // true quando a simulação "bater" em alguma coisa
        for (int i = 0; i < 500; i++) {
            x += vx;
            y += vy;

            // ricochete nas paredes (a mesma regra do mover)
            if (x < raio) {
                x = raio;
                vx = -vx;
            } else if (x > mundo.getGrelha().largura() - raio) {
                x = mundo.getGrelha().largura() - raio;
                vx = -vx;
            }

            // se bateu no teto ou numa bolha: desenha só mais uns pontinhos e acaba
            if (!last && (y <= raio || mundo.getGrelha().colide(x, y))) {
                last = true;
                i = 500 - 3;
            }

            // só desenha um ponto de 3 em 3 passos; o "imprimirAt" vai mudando
            // de ciclo para ciclo, o que dá a ilusão de os pontos andarem
            if (i % 3 == Math.round(imprimirAt))
                g.fillOval((int) x - 2, (int) y - 2, 5, 5);
        }

        // avança a "animação" dos pontinhos para o próximo desenho
        imprimirAt += 0.16;
        if (imprimirAt > 2)
            imprimirAt = 0;
    }

    /**
     * OPERAÇÃO PRIMITIVA: a cor dos pontinhos da mira.
     * Cada filha escolhe a sua (ex.: a cor da bolha, ou cinzento para a bomba).
     *
     * @return a cor da mira, ou null se a mira não deve ser desenhada
     */
    protected abstract Color getCorMira();
    
    
    protected   Mundo  getMundo() {
		return mundo;
	}
    
    protected Point2D.Float getPosicao() {
		return posicao;
	}
    
	/**
	 * PROTOTYPE: cópia rasa de todos os atributos.
	 * As filhas fazem override para copiar a sério o que não pode ser partilhado.
	 * A posição e a direção não precisam: o disparar() dá-lhes valores novos.
	 */
	@Override
	public ProjetilRicochete clone() {
		try {
			return (ProjetilRicochete) super.clone();   // cópia campo a campo (da Object)
		} catch (CloneNotSupportedException e) {
			// nunca acontece, porque a classe implementa Cloneable
			throw new IllegalStateException("Não foi possível clonar o projétil", e);
		}
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	

	
}
