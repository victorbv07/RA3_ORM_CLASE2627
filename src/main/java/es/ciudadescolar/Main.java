package es.ciudadescolar;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import es.ciudadescolar.instituto.Alumno;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;

public class Main {
    private static final Logger LOG = LoggerFactory.getLogger(Main.class);
    private static final EntityManagerFactory EMF = Persistence.createEntityManagerFactory("PersistenciaInstituto");

    public static void main(String[] args) {

        guardarAlumnoJuanito();

        modificarAlumnoJuanito();

        //borrarAlumnoInicial();

        borradoFakeAlumnoInicial();

        // Lo ultimo que hagamos sera cerrar el pool de conexiones
        LOG.debug("Se procede a cerrar el pool de conexiones");
        if (EMF.isOpen())
            EMF.close();

    }

    public static void guardarAlumnoJuanito() {

        EntityManager em = null;
        EntityTransaction trans = null;

        Alumno alumno = new Alumno("Juanito", "juanito@educa.madrid.org");

        LOG.info(alumno.toString());

        try {
            // Le pido una conexión al pool con esta sentencia
            em = EMF.createEntityManager();

            // Creo una transacción a partir del EntityManager creado antes
            trans = em.getTransaction();

            // Abro la transacción
            trans.begin();

            /*
             * Para guardar el alumno, incluimos el objeto alumno en el contexto de
             * persistencia. Cuando llegue el flush()
             * por ejemplo con el commit(), Hibernate se asegurará de guardarlo
             */
            em.persist(alumno);

            // Establezco el commit y ahora si, Hibernate lo guarda
            trans.commit();
        } catch (RuntimeException e) {
            LOG.error("Error durante el guardado del alumno: " + e.getMessage());
            if (trans != null && trans.isActive()) {
                LOG.debug("Se procede a realizar rollback de la transacción");
                trans.rollback();
            }
        } finally {
            LOG.debug("Se procede a cerrar la conexión");
            if (em != null && em.isOpen())
                em.close();
        }

        // Alumno ha dejado de estar administrado tras el cierre del EntityManager
        // (detached)
        LOG.info(alumno.toString());
        alumno.setEmail("juanito_nuevo@educa.madrid.org");

    }

    public static void modificarAlumnoJuanito() {
        EntityManager em = null;
        EntityTransaction trans = null;

        try {
            em = EMF.createEntityManager();
            trans = em.getTransaction();
            trans.begin();
            // mediante find() puedo consultar un objeto por PK en la BD
            Alumno alumno2 = em.find(Alumno.class, 2L);
            if (alumno2 == null) {
                LOG.warn("El alumno con PK[2L] no existe");
            } else {
                // una vez localizado con find(), ese objeto alumno2 estara administrado
                LOG.info(alumno2.toString());

                // evidenciamos el dirty checking donde el ORM monitoriza el objeto persistente
                // y traslada su estado ultimo
                // antes del flush que se desencadena con el commit()
                // no bajan los updates intermedios
                alumno2.setEmail("juanito_nuevo_2@educa.madrid.org");
                alumno2.setEmail("juanito_nuevo_3@educa.madrid.org");
                alumno2.setEmail("juanito_nuevo_4@educa.madrid.org");
            }
        } catch (RuntimeException e) {
            LOG.error("Error de persistencia" + e.getMessage());
            if (trans != null && trans.isActive()) {
                LOG.debug("Se procede a realizar rollback de la transacción");
                trans.rollback();
            }
        } finally {
            LOG.debug("Se procede a cerrar la conexión");
            if (em != null && em.isOpen()) {
                LOG.debug("Se procede a cerrar la conexion");
                em.close();
            }

            em.close();

        }
    }

    private static void borrarAlumnoInicial() {
        EntityManager em = null;
        EntityTransaction trans = null;
        Alumno alumnoBor = null;

        try {
            em = EMF.createEntityManager();
            trans = em.getTransaction(); // dado que voy a realizar cambios en la BD, necesito transaccion
            trans.begin(); // hasta no iniciar la transaccion, no podre llevar a cabo los cambios (borrado)

            alumnoBor = em.find(Alumno.class, 1L);
            if (alumnoBor != null) {
                LOG.debug("Marcado para borrar el alumno: " + alumnoBor.toString());
                em.remove(alumnoBor); // solo podemos marcar para borrar
                // a partir de aquí el ORM debe asegurarse de que este objeto es borrado de la
                // BD cuando llegue el flush
            }
            trans.commit();
            LOG.debug("Se ha borrado el alumno correctamente");

        } catch (RuntimeException e) {
            LOG.error("Error durante el borrado de alumno: " + e.getMessage());
        } finally {
            if (em != null && em.isOpen()) {
                LOG.debug("Cerrando EntityManager tras el intento de borrado");
                em.close();
            }
        }

    }

    private static void borradoFakeAlumnoInicial() {
        EntityManager em = null;
        EntityTransaction trans = null;
        Alumno alumnoBor = null;

        try {
            em = EMF.createEntityManager();
            trans = em.getTransaction(); // dado que voy a realizar cambios en la BD, necesito transaccion
            trans.begin(); // hasta no iniciar la transaccion, no podre llevar a cabo los cambios (borrado)

            alumnoBor = em.find(Alumno.class, 1L);
            if (alumnoBor != null) {
                LOG.debug("Marcado para borrar el alumno: " + alumnoBor.toString());
                em.remove(alumnoBor); // solo podemos marcar para borrar
                // a partir de aquí el ORM debe asegurarse de que este objeto es borrado de la
                // BD cuando llegue el flush
            }

            LOG.debug("Haciendo flush explícito");
            em.flush(); // trasñada ñps cambios explicitamente a la BD. Pero ojo! no cierra la transaccion
            LOG.debug("Flush completado");

            /*em.persist(alumnoBor);
            LOG.debug("Desmarcando el alumno para ser borrado. No queremos que se borre finalmente");

            LOG.debug("Haciendo commit");
            trans.commit();
            LOG.info("Se ha borrado el alumno correctamente");
            */

            trans.rollback();
            LOG.debug("Forzamos el rollback para cerrar la transaccion sin trasladar los cambios a la BD");

            alumnoBor = em.find(Alumno.class, 1L);
            if (alumnoBor != null) {
                LOG.info("El alumno no borrado: " + alumnoBor.toString());
            }else{
                LOG.warn("El alumno 1L no esta en la BD");
            }

        } catch (RuntimeException e) {
            LOG.error("Error durante el borrado de alumno: " + e.getMessage());
            trans.rollback(); // si hay error, debemos asegurar el cierre de la transacción.
        } finally {
            if (em != null && em.isOpen()) {
                LOG.debug("Cerrando EntityManager tras el intento de borrado");
                em.close();
            }
        }
    }

}