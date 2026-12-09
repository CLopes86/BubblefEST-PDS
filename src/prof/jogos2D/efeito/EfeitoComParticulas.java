package prof.jogos2D.efeito;

import java.awt.Graphics2D;

import prof.jogos2D.particula.MotorParticulas;

public class EfeitoComParticulas extends EfeitoBase {

	MotorParticulas particulas;

	public EfeitoComParticulas(MotorParticulas particulas) {
		this.particulas = particulas;
	}

	public EfeitoComParticulas(EfeitoListener listener, MotorParticulas particulas) {
		super(listener);
		this.particulas = particulas;
	}

	@Override
	public void desenhar(Graphics2D g) {
		particulas.desenhar(g);
	}

	@Override
	public void atualizar() {
		particulas.atualizar();
	}

	@Override
	public void reset() {
	}

	@Override
	protected boolean estaTerminado() {
		return particulas.numeroAtivas() == 0;
	}
}
