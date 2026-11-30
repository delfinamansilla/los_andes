import React, { useEffect, useState } from "react";
import NavbarAdmin from "./NavbarAdmin";
import { API_URL } from "../config";
import "../styles/SociosPendientes.css";

interface Usuario{
    id:number;
    nombreCompleto:string;
    dni:string;
    mail:string;
	cod_pais: string;
    telefono:string;
}

const SociosPendientes = () =>{

    const [socios,setSocios]=useState<Usuario[]>([]);
	const [errorAprobar, setErrorAprobar] = useState<string | null>(null);
	const [paginaActual, setPaginaActual] = useState(1);
	    const PAGE_SIZE = 10;

 
		const cargarSocios=()=>{

		    fetch(API_URL + "/usuario?action=pendientes")
		    .then(r=>r.json())
		    .then(data=>{

		        const sociosAdaptados = data.map((u:any)=>({
		            ...u,
		            nombreCompleto: u.nombre_completo
		        }));

		        setSocios(sociosAdaptados);

		    });

    }

    useEffect(()=>{
        cargarSocios();
    },[]);

    const aprobar=(id:number)=>{

        const params=new URLSearchParams();
        params.append("action","aprobar");
        params.append("id",id.toString());

        fetch(API_URL+"/usuario",{
            method:"POST",
            headers:{
                "Content-Type":"application/x-www-form-urlencoded"
            },
            body:params.toString()
        })
        .then(async (res)=>{
			if (!res.ok) {
			                const data = await res.json();
			                setErrorAprobar(data.error || 'No se pudo aprobar el usuario.');
			            } else {
			                setErrorAprobar(null);
			            }
			            cargarSocios();
        });

    }
	
	const totalPaginas = Math.ceil(
	        socios.length / PAGE_SIZE
	    );

    const indiceInicio = (paginaActual - 1) * PAGE_SIZE;

    const indiceFin = indiceInicio + PAGE_SIZE;

    const sociosVisibles = socios.slice(
        indiceInicio,
        indiceFin
    );

    const paginaAnterior = () => {
        if (paginaActual > 1) {
            setPaginaActual(paginaActual - 1);
        }
    };

    const paginaSiguiente = () => {
        if (paginaActual < totalPaginas) {
            setPaginaActual(paginaActual + 1);
        }
    };

    const irAPagina = (pagina: number) => {
        setPaginaActual(pagina);
    };

	return (

	        <div className="socios-pendientes-page">
	            <NavbarAdmin />
	            <div className="socios-pendientes-content">
	                <div className="socios-pendientes-container">
	                    <h2>Socios pendientes de aprobación</h2>
						{errorAprobar && <p style={{ color: '#b91c1c', fontWeight: 600, textAlign: 'center' }}>{errorAprobar}</p>}
	                    {socios.length === 0 ? (
	                        <p>No hay socios pendientes de aprobación.</p>
	                    ) : (
	                        <>
	                            <table className="socios-table">
	                                <thead>
	                                    <tr>
	                                        <th>Nombre</th>
	                                        <th>DNI</th>
	                                        <th>Mail</th>
	                                        <th>Teléfono</th>
	                                        <th></th>
	                                    </tr>
	                                </thead>
	                                <tbody>
	                                    {sociosVisibles.map(s => (
	                                        <tr key={s.id}>
	                                            <td>{s.nombreCompleto}</td>
	                                            <td>{s.dni}</td>
	                                            <td>{s.mail}</td>
	                                            <td>{s.cod_pais} {s.telefono}</td>
	                                            <td className="acciones-socio">
	                                                <button
	                                                    className="btn-aprobar"
	                                                    onClick={() => aprobar(s.id)}
	                                                >
	                                                    Aprobar
	                                                </button>
	                                            </td>
	                                        </tr>
	                                    ))}
	                                </tbody>
	                            </table>

	                            {totalPaginas > 1 && (
	                                <div className="paginacion">
	                                    <button
	                                        className="btn-paginacion"
	                                        onClick={paginaAnterior}
	                                        disabled={paginaActual === 1}
	                                    >
	                                        ‹
	                                    </button>
	                                    {Array.from(
	                                        { length: totalPaginas },
	                                        (_, index) => index + 1
	                                    ).map(pagina => (
	                                        <button
	                                            key={pagina}
	                                            className={
	                                                paginaActual === pagina
	                                                    ? "btn-paginacion activo"
	                                                    : "btn-paginacion"
	                                            }
	                                            onClick={() => irAPagina(pagina)}
	                                        >
	                                            {pagina}
	                                        </button>
	                                    ))}

	                                    <button
	                                        className="btn-paginacion"
	                                        onClick={paginaSiguiente}
	                                        disabled={paginaActual === totalPaginas}
	                                    >
	                                        ›
	                                    </button>
	                                </div>
	                            )}
	                        </>
	                    )}
	                </div>
	            </div>
	        </div>
	    );
	};
			
export default SociosPendientes;