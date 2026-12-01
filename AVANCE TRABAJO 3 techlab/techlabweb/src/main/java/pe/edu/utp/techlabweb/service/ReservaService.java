package pe.edu.utp.techlabweb.service;

import java.util.List;

import org.springframework.stereotype.Service;
import pe.edu.utp.techlabweb.dto.Reserva;
import pe.edu.utp.techlabweb.repository.ReservaRepository;

@Service
public class ReservaService {

    private final ReservaRepository reservaRepository;

    public ReservaService(ReservaRepository reservaRepository) {
        this.reservaRepository = reservaRepository;
    }

    public List<Reserva> listar() {
        return reservaRepository.findAllByOrderByFechaAscHoraAsc();
    }

    public void agregar(Reserva reserva) {
        reserva.setId(null);
        reservaRepository.save(reserva);
    }

    public void guardar(Reserva reserva) {
        agregar(reserva);
    }

    public void eliminar(Long id) {
        reservaRepository.deleteById(id);
    }
}