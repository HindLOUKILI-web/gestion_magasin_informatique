package service;

import entities.Produit;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateUtil;

public class ProduitService {

    // Ajouter un produit
    public void ajouter(Produit p) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();
        session.save(p);
        tx.commit();
        session.close();
    }

    // Modifier un produit
    public void modifier(Produit p) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();
        session.update(p);
        tx.commit();
        session.close();
    }

    // Supprimer un produit
    public void supprimer(int id) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();
        Produit p = (Produit) session.get(Produit.class, id);
        if (p != null) session.delete(p);
        tx.commit();
        session.close();
    }

    // Lister tous les produits
    public List<Produit> listerTous() {
        Session session = HibernateUtil.getSessionFactory().openSession();
        List<Produit> liste = session.createQuery("FROM Produit").list();
        session.close();
        return liste;
    }

    // Rechercher par libelle ou type
    public List<Produit> rechercher(String motCle) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        String hql = "FROM Produit p WHERE lower(p.libelle) LIKE :mot OR lower(p.type) LIKE :mot";
        List<Produit> liste = session.createQuery(hql)
                .setParameter("mot", "%" + motCle.toLowerCase() + "%")
                .list();
        session.close();
        return liste;
    }
}