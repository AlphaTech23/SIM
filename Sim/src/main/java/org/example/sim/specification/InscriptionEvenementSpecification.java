package org.example.sim.specification;

import org.example.sim.models.InscriptionEvenement;
import org.example.sim.models.dto.InscriptionEvenementSearch;
import org.example.sim.utils.WebUtils;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;

import java.util.ArrayList;
import java.util.List;

public class InscriptionEvenementSpecification {

    public static Specification<InscriptionEvenement> filter(InscriptionEvenementSearch object) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            System.out.println("🔍 TEMPLATE DEBUG: name=id | columnType=[serial] | isText=false | isNumeric=true");

            
            if(object.getId()!=null){
                predicates.add(
                    criteriaBuilder.equal(
                        root.get("id"), object.getId()
                    )
                );
            }
            
            System.out.println("🔍 TEMPLATE DEBUG: name=idevenementEvenements | columnType=[integer] | isText=false | isNumeric=true");

            
            if(object.getIdevenementEvenements()!=null){
                predicates.add(
                    criteriaBuilder.equal(
                        root.get("idevenementEvenements"), object.getIdevenementEvenements()
                    )
                );
            }
            
            System.out.println("🔍 TEMPLATE DEBUG: name=idutilisateurMembres | columnType=[integer] | isText=false | isNumeric=true");

            
            if(object.getIdutilisateurMembres()!=null){
                predicates.add(
                    criteriaBuilder.equal(
                        root.get("idutilisateurMembres"), object.getIdutilisateurMembres()
                    )
                );
            }
            
            System.out.println("🔍 TEMPLATE DEBUG: name=dateInscription | columnType=[timestamp] | isText=false | isNumeric=false");

            
            if(object.getDateInscription()!=null){
                predicates.add(
                    criteriaBuilder.equal(
                        root.get("dateInscription"), object.getDateInscription()
                    )
                );
            }
            WebUtils.addInterval(criteriaBuilder, root.get("dateInscription"), object.getDateInscriptionMin(), object.getDateInscriptionMax(), predicates);
            
            
            return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
        };
    }
}
