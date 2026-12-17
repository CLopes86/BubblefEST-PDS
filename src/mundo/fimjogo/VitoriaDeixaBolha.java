package mundo.fimjogo;

import java.awt.Point;

import bolha.Bolha;
import bolha.Cor;
import mundo.Grelha;
import mundo.Mundo;


/**
 * Objetivo de VITÓRIA: rebentar todas as bolhas, menos uma bolha
 * numa posição específica (essa tem de ficar).
 * No ficheiro .nvl aparece como: DEIXABOLHA,col,lin
 *
 * É uma FOLHA do padrão Composite.
 * NOVA funcionalidade: não existia no código original.
 */
public class VitoriaDeixaBolha implements Objetivo{
	private Point posicao;

	 /**
     * CONSTRUTOR: cria o objetivo e guarda a posição da bolha protegida.
     *
     * @param posicao a posição (coluna, linha) da bolha que não pode ser rebentada
     */
	public VitoriaDeixaBolha(Point posicao) {
		this.posicao = posicao;
		
	}
	
	 /**
     * O objetivo é atingido quando a bolha protegida ainda existe
     * e não há mais nenhuma bolha com cor na grelha.
     * As bolhas sem cor (rocha, aparafusada) não contam, porque não
     * se podem rebentar (a mesma regra do estaVazia() da Grelha).
     *
     * @param m o mundo no estado atual
     * @return true se só resta a bolha protegida (além das bolhas sem cor)
     */
	@Override
	public boolean atingido(Mundo m) {
		Grelha  grelha = m.getGrelha();
		Bolha protegida = grelha.getBolha(posicao);
		
		// Passo 2: se já não está lá (null), o jogador rebentou-a → não ganhou
		if (protegida == null)
			return false;
		
		 // Passo 3: percorre todas as bolhas da grelha, uma a uma.
        // "for (Bolha b : lista)" lê-se: "para cada bolha b da lista..."
		for (Bolha b : grelha.getBolhas()) {
			
			 // Se for a própria bolha protegida, ignora-a.
            // "continue" salta para a próxima bolha do ciclo.
			if (b == protegida)
				continue;
			
			// Se não tiver cor (rocha ou aparafusada), também se ignora
			if (b.getCor() == Cor.SEM_COR)
				continue;
			
			 // Se chegou aqui, é OUTRA bolha com cor → ainda não ganhou.
            // O "return" sai logo do método (não vale a pena ver as restantes).
			return false;
			
		}
		
		// Passo 4: percorreu todas e não encontrou nenhuma a mais → ganhou!
		return true;
	}

}













