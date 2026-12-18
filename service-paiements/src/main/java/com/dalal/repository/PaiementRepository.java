package com.dalal.repository;

import com.dalal.entity.Paiement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;

public interface PaiementRepository extends JpaRepository<Paiement, Long> {
    @Query("SELECT COALESCE(SUM(p.montant), 0) FROM Paiement p WHERE p.idFacture = :idFacture")
    BigDecimal calculerTotalPaye(@Param("idFacture") Long idFacture);
}
