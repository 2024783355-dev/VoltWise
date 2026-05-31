package com.aliesa.voltwise;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import java.util.List;

public class RecordAdapter extends BaseAdapter {

    private Context context;
    private List<BillModel> billList;
    private LayoutInflater inflater;

    public RecordAdapter(Context context, List<BillModel> billList) {
        this.context = context;
        this.billList = billList;
        this.inflater = LayoutInflater.from(context);
    }

    @Override
    public int getCount() {
        return billList == null ? 0 : billList.size();
    }

    @Override
    public Object getItem(int position) {
        return billList == null ? null : billList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return billList == null ? 0 : billList.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = inflater.inflate(R.layout.list_item_record, parent, false);
            holder = new ViewHolder();
            holder.tvMonthInitial = convertView.findViewById(R.id.tvMonthInitial);
            holder.tvMonth = convertView.findViewById(R.id.tvMonth);
            holder.tvFinalCost = convertView.findViewById(R.id.tvFinalCost);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        BillModel bill = billList.get(position);

        if (bill != null) {
            // Set month initial (first letter)
            String month = bill.getMonth();
            if (month != null && month.length() > 0) {
                holder.tvMonthInitial.setText(month.substring(0, 1));
                holder.tvMonth.setText(month);
            } else {
                holder.tvMonthInitial.setText("?");
                holder.tvMonth.setText("Unknown");
            }

            // Set final cost
            holder.tvFinalCost.setText(String.format("RM %.2f", bill.getFinalCost()));
        }

        return convertView;
    }

    static class ViewHolder {
        TextView tvMonthInitial;
        TextView tvMonth;
        TextView tvFinalCost;
    }
}