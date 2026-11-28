package com.agence.location.dao;

import com.agence.location.entities.Paiement;
import com.agence.location.entities.enums.TypePaiement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface PaiementRepository extends JpaRepository<Paiement, Long> {

    List<Paiement> findByReservationIdOrderByDatePaiementAsc(Long reservationId);

    @Query("select coalesce(sum(p.montant), 0) from Paiement p "
            + "where p.reservation.id = :reservationId and p.type = :type")
    BigDecimal totalParType(@Param("reservationId") Long reservationId,
                            @Param("type") TypePaiement type);

    @Query("select coalesce(sum(p.montant), 0) from Paiement p "
            + "where p.type <> com.agence.location.entities.enums.TypePaiement.CAUTION "
            + "and p.type <> com.agence.location.entities.enums.TypePaiement.REMBOURSEMENT")
    BigDecimal chiffreAffairesBrut();

    @Query("select coalesce(sum(p.montant), 0) from Paiement p "
            + "where p.type = com.agence.location.entities.enums.TypePaiement.REMBOURSEMENT")
    BigDecimal totalRembourse();
}
