package org.example.sim.specification;

import org.example.sim.models.Evenement;
import org.example.sim.models.dto.EvenementSearch;
import org.example.sim.utils.WebUtils;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;

import java.util.ArrayList;
import java.util.List;

public class EvenementSpecification {

    public static Specification<Evenement> filter(EvenementSearch object) {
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
            
            System.out.println("🔍 TEMPLATE DEBUG: name=titreEvenement | columnType=[varchar] | isText=true | isNumeric=false");

            
            WebUtils.addLikeIfPresent(criteriaBuilder, root.get("titreEvenement"), object.getTitreEvenement(), predicates);
            
            System.out.println("🔍 TEMPLATE DEBUG: name=lieuEvenement | columnType=[varchar] | isText=true | isNumeric=false");

            
            WebUtils.addLikeIfPresent(criteriaBuilder, root.get("lieuEvenement"), object.getLieuEvenement(), predicates);
            
            System.out.println("🔍 TEMPLATE DEBUG: name=dateEvenement | columnType=[timestamp] | isText=false | isNumeric=false");

            
            if(object.getDateEvenement()!=null){
                predicates.add(
                    criteriaBuilder.equal(
                        root.get("dateEvenement"), object.getDateEvenement()
                    )
                );
            }
            WebUtils.addInterval(criteriaBuilder, root.get("dateEvenement"), object.getDateEvenementMin(), object.getDateEvenementMax(), predicates);
            
            System.out.println("🔍 TEMPLATE DEBUG: name=dateFin | columnType=[timestamp] | isText=false | isNumeric=false");

            
            if(object.getDateFin()!=null){
                predicates.add(
                    criteriaBuilder.equal(
                        root.get("dateFin"), object.getDateFin()
                    )
                );
            }
            WebUtils.addInterval(criteriaBuilder, root.get("dateFin"), object.getDateFinMin(), object.getDateFinMax(), predicates);
            
            System.out.println("🔍 TEMPLATE DEBUG: name=descriptions | columnType=[text] | isText=true | isNumeric=false");

            
            WebUtils.addLikeIfPresent(criteriaBuilder, root.get("descriptions"), object.getDescriptions(), predicates);
            
            System.out.println("🔍 TEMPLATE DEBUG: name=miniatureEvenement | columnType=[varchar] | isText=true | isNumeric=false");

            
            WebUtils.addLikeIfPresent(criteriaBuilder, root.get("miniatureEvenement"), object.getMiniatureEvenement(), predicates);
            
            System.out.println("🔍 TEMPLATE DEBUG: name=idvisibiliteVisibilites | columnType=[integer] | isText=false | isNumeric=true");

            
            if(object.getIdvisibiliteVisibilites()!=null){
                predicates.add(
                    criteriaBuilder.equal(
                        root.get("idvisibiliteVisibilites"), object.getIdvisibiliteVisibilites()
                    )
                );
            }
            
            System.out.println("🔍 TEMPLATE DEBUG: name=idorganisateurMembres | columnType=[integer] | isText=false | isNumeric=true");

            
            if(object.getIdorganisateurMembres()!=null){
                predicates.add(
                    criteriaBuilder.equal(
                        root.get("idorganisateurMembres"), object.getIdorganisateurMembres()
                    )
                );
            }
            
            
            return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
        };
    }
}
