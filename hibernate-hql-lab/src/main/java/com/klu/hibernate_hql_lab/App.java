package com.klu.hibernate_hql_lab;

import org.hibernate.*;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;
import java.util.List;

public class App {

    public static void main(String[] args) {

        SessionFactory factory = new Configuration()
                .configure()
                .addAnnotatedClass(Product.class)
                .buildSessionFactory();

        Session session = factory.openSession();
        session.beginTransaction();
        session.persist(new Product("Laptop", "Electronics", 55000, 5));
        session.persist(new Product("Mouse", "Electronics", 500, 20));
        session.persist(new Product("Chair", "Furniture", 3000, 10));
        session.persist(new Product("Table", "Furniture", 7000, 0));
        session.persist(new Product("Pen", "Stationery", 20, 100));
        session.persist(new Product("Notebook", "Stationery", 60, 50));
        session.persist(new Product("Phone", "Electronics", 25000, 7));
        session.persist(new Product("Bag", "Accessories", 1500, 15));

        session.getTransaction().commit();

        session.beginTransaction();

        Query<Product> asc = session.createQuery(
                "from Product p order by p.price asc", Product.class);
        System.out.println("Price ASC:");
        asc.list().forEach(p -> System.out.println(p.getName()+" "+p.getPrice()));

      
        Query<Product> desc = session.createQuery(
                "from Product p order by p.price desc", Product.class);
        System.out.println("Price DESC:");
        desc.list().forEach(p -> System.out.println(p.getName()+" "+p.getPrice()));

        Query<Product> qtySort = session.createQuery(
                "from Product p order by p.quantity desc", Product.class);
        System.out.println("Quantity Highest:");
        qtySort.list().forEach(p -> System.out.println(p.getName()+" "+p.getQuantity()));

        Query<Product> page1 = session.createQuery("from Product", Product.class);
        page1.setFirstResult(0);
        page1.setMaxResults(3);
        System.out.println("First 3 Products:");
        page1.list().forEach(p -> System.out.println(p.getName()));
        Query<Product> page2 = session.createQuery("from Product", Product.class);
        page2.setFirstResult(3);
        page2.setMaxResults(3);
        System.out.println("Next 3 Products:");
        page2.list().forEach(p -> System.out.println(p.getName()));

       
        Long total = session.createQuery(
                "select count(p) from Product p", Long.class)
                .getSingleResult();
        System.out.println("Total Products: "+total);

       
        Long available = session.createQuery(
                "select count(p) from Product p where p.quantity > 0",
                Long.class).getSingleResult();
        System.out.println("Available Products: "+available);

     
        List<Object[]> groupCount = session.createQuery(
                "select p.description, count(p) from Product p group by p.description",
                Object[].class).list();
        System.out.println("Grouped Count:");
        for(Object[] row : groupCount){
            System.out.println(row[0]+" -> "+row[1]);
        }

      
        Object[] minMax = session.createQuery(
                "select min(p.price), max(p.price) from Product p",
                Object[].class).getSingleResult();
        System.out.println("Min Price: "+minMax[0]);
        System.out.println("Max Price: "+minMax[1]);

      
        session.createQuery(
                "select p.description from Product p group by p.description",
                String.class)
                .list()
                .forEach(System.out::println);

        Query<Product> range = session.createQuery(
                "from Product p where p.price between :min and :max",
                Product.class);
        range.setParameter("min", 1000);
        range.setParameter("max", 10000);
        System.out.println("Price Range 1000-10000:");
        range.list().forEach(p -> System.out.println(p.getName()));

   
        System.out.println("Starts with P:");
        session.createQuery("from Product p where p.name like 'P%'", Product.class)
                .list().forEach(p -> System.out.println(p.getName()));

        System.out.println("Ends with e:");
        session.createQuery("from Product p where p.name like '%e'", Product.class)
                .list().forEach(p -> System.out.println(p.getName()));

        System.out.println("Contains top:");
        session.createQuery("from Product p where p.name like '%top%'", Product.class)
                .list().forEach(p -> System.out.println(p.getName()));

        System.out.println("Name length = 5:");
        session.createQuery("from Product p where length(p.name)=5", Product.class)
                .list().forEach(p -> System.out.println(p.getName()));

        session.getTransaction().commit();
        session.close();
        factory.close();
    }
}