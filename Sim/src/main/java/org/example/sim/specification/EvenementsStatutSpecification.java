package org.example.sim.specification;

import org.example.sim.models.EvenementsStatut;
import org.example.sim.models.dto.EvenementsStatutSearch;
import org.example.sim.utils.WebUtils;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;

import java.util.ArrayList;
import java.util.List;

public class EvenementsStatutSpecification {

    public static Specification<EvenementsStatut> filter(EvenementsStatutSearch object) {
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
            
            System.out.println("🔍 TEMPLATE DEBUG: name=idstatutevenementStatutEvenements | columnType=[integer] | isText=false | isNumeric=true");

            
            if(object.getIdstatutevenementStatutEvenements()!=null){
                predicates.add(
                    criteriaBuilder.equal(
                        root.get("idstatutevenementStatutEvenements"), object.getIdstatutevenementStatutEvenements()
                    )
                );
            }
            
            System.out.println("🔍 TEMPLATE DEBUG: name=idmodifieurMembres | columnType=[integer] | isText=false | isNumeric=true");

            
            if(object.getIdmodifieurMembres()!=null){
                predicates.add(
                    criteriaBuilder.equal(
                        root.get("idmodifieurMembres"), object.getIdmodifieurMembres()
                    )
                );
            }
            
            System.out.println("🔍 TEMPLATE DEBUG: name=dateModification | columnType=[timestamp] | isText=false | isNumeric=false");

            
            if(object.getDateModification()!=null){
                predicates.add(
                    criteriaBuilder.equal(
                        root.get("dateModification"), object.getDateModification()
                    )
                );
            }
            WebUtils.addInterval(criteriaBuilder, root.get("dateModification"), object.getDateModificationMin(), object.getDateModificationMax(), predicates);
            
            
            return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
        };
    }
}
