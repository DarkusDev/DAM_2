package com.example.sharedpreferenceslistacompra;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import java.util.ArrayList;

class Adaptador extends BaseAdapter{

    private Context miContexto;
    private ArrayList<String> miArrayList;

    public Adaptador(Context miContexto, ArrayList<String> miArrayList){
        this.miContexto=miContexto;
        this.miArrayList=miArrayList;
    }
    @Override
    public int getCount() {
        //return 0;
        //Debemos modificar el valor devuelto para que dé el tamaño del ArrayList (nº de items del ListView)
        return miArrayList.size();
    }

    @Override
    public Object getItem(int position) {
        return null;
        //Podemos modificar el valor devuelto por defecto (el anterior), pero no es estrictamente necesario
        //para que funcione. En todo caso en ciertas ocasiones sí puede ser interesante por ejemplo devolver:
        //return miArrayList.get(position);

    }

    @Override
    public long getItemId(int position) {
        return 0;
        //No hace falta normalmente modificarlo. Quizá podríamos devolver el identificador del modelo del objeto
        //siempre y cuando éste sea numérico, pero en todo caso, una cosa es el identificador del item del ListView
        //y otra el identificador del objeto que queremos representar
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        //return null;
        //Debemos modificar el valor devuelto para que devuelva la vista correspondiente a un item
        LayoutInflater layoutInflater=LayoutInflater.from(miContexto);
        convertView=layoutInflater.inflate(R.layout.item, null);

        TextView tvArticuloItem=(TextView)convertView.findViewById(R.id.tvArticuloItem);
        ImageButton imgbEditarItem=(ImageButton) convertView.findViewById(R.id.imgbEditarItem);
        ImageButton imgbBorrarItem=(ImageButton) convertView.findViewById(R.id.imgbBorrarItem);

        tvEditarArticulo.setText(miArrayList.get(position));

        imgbEditarItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                MainActivity.actualizar(position);
            }
        });

        imgbBorrarItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
               MainActivity.eliminar(position);
            }
        });

        return convertView;
    }



}
