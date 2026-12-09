# Proyecto EcoPrint

Nuestro proyecto se centra en **EcoPrint**, un centro de impresión que recibe varias solicitudes de sus clientes para poder imprimir documentos y afiches, por lo cual nosotros decidimos reconstruir la aplicación desde cero para su desarrollo optimo.

Primero iniciamos haciendo la estructura principal del proyecto con **javaFX** y con conector **MySQL** para poder conectar la aplicación a la Base de Datos correctamente.

Segundo, hicimos las clases correspondientes usando el Modelo del negocio que se nos fue dado, por lo cual la primera se creo fue la clase **Cliente**, que sirve para almacenar los datos dados por el cliente a la hora de pedir su copia y que esta los guarde, con esto se hace la interface **Resumible** que sirve para crear los subtipos **calcularValor()** y **obtenerResumen()** que usaran en la primera clase abstracta **OrdenImpresión**, a esta le creamos sus atributos correspondientes junto al atributo **cliente** que nos ayuda a saber el estado de este y las validaciones de cada uno de los atributos restantes.
Después creamos sus clases hijas llamadas **Documento** y **Afiche**, las cuales heredan directamente de **OrdenImpresión** para poder calcular sus respectivos datos sobre las copias pedidas por los clientes.

Tercero, se agrego todos los datos e información de las clases a la Base de Datos creando la clase **ConexionBD** que se agrega a la Base de Datos junto a su persistencia/controlador de errores llamada **PersistenciaException**, la cual incluye el **schema** para la creación de la Base de Datos localmente y sus tablas correspondientes en base al caso dado.

Cuartó, se empezó a crear las clases **DAO** llamadas **ClienteDAO** y **OrdenDAO**, las cuales están junto a la **ConexionBD** y la **PersistenciaException** crean sus subtipos para poder apoyar a la creación de la interfaz visual y a la Base de Datos como tal, en el package **dao** nosotros otro package llamado **impl** que este resguarda otras clases **DAO** llamadas **ClienteDAOImpl** y **OrdenDAOImpl**, las cuales implementan sus respectivas clases que sirven para conectarse directamente con la Base de Datos para que los subtipos creados en **ClienteDAO** y **OrdenDAO** puedan ser usados.

Quinto, después usando las clases, empezamos a crear el apartado visual usando **javaFX**, usando eso en el **MainView** se creo el primer layout para la aplicación, de ahí creando los controladores **EcoprintController** y **OrdenFormController** y el repositorio **EcoprintRepository**, con estos empezamos a conectar lo hecho en el apartado visual para poder hacer que la aplicación funcione de buena apropiada y así finalizar con nuestro proyecto.
