import React, { useState, useEffect } from 'react';
import ImportAccountBalancesModal from "../components/ImportMailBalancesModal";

function Accounts() {
    const [accounts, setAccounts] = useState([]);
    const [loading, setLoading] = useState(true);
    const [showImportBalancesModal, setShowImportBalancesModal] = useState(false);
    const [sortField, setSortField] = useState('name');
    const [sortDirection, setSortDirection] = useState('asc');

    useEffect(() => {
        fetchAccounts();
    }, []);

    const fetchAccounts = async () => {
        try {
            const response = await fetch(`${process.env.REACT_APP_API_URL}/api/accounts/`);
            if (!response.ok) throw new Error('Failed to fetch accounts');
            const data = await response.json();
            setAccounts(Array.isArray(data) ? data : []);
        } catch (err) {
            // Mock data for demonstration
            setAccounts([
                { id: 1, name: 'Checking Account', institution: 'Chase Bank', balance: 5234.56, type: 'Checking' },
                { id: 2, name: 'Savings Account', institution: 'Chase Bank', balance: 15000.00, type: 'Savings' },
                { id: 3, name: 'Credit Card', institution: 'American Express', balance: -1250.43, type: 'Credit' }
            ]);
        } finally {
            setLoading(false);
        }
    };

    const handleImportAccountBalances = async () => {
        try {
            const response = await fetch(`${process.env.REACT_APP_API_URL}/api/accounts/balances/import`, {
                method: 'GET'
            });

            if (!response.ok) {
                alert('Failed to import account balances');
                console.log(response)
                throw new Error('Failed to import account balances');
            }

            const importResponse = await response.json();
            console.log(importResponse);

            setShowImportBalancesModal(false);

            alert('Balances imported from mail successfully!');
        } catch (err) {
            console.error('Error importing account balances:', err);
            alert('Failed to import account balances');
        }
    };

    const getSortIcon = (field) => {
        if (sortField !== field) return '↕️';
        return sortDirection === 'asc' ? '↑' : '↓';
    };

    const handleSort = (field) => {
        if (sortField === field) {
            setSortDirection(sortDirection === 'asc' ? 'desc' : 'asc');
        } else {
            setSortField(field);
            setSortDirection('asc');
        }
    };

    const sortedAccounts = [...accounts].sort((a, b) => {
        let aVal = a[sortField];
        let bVal = b[sortField];

        // Push empty values to the bottom regardless of direction
        if (aVal == null && bVal == null) return 0;
        if (aVal == null) return 1;
        if (bVal == null) return -1;

        if (sortField === 'last_updated') {
            aVal = new Date(aVal);
            bVal = new Date(bVal);
        } else if (sortField === 'balance') {
            aVal = parseFloat(aVal);
            bVal = parseFloat(bVal);
        } else if (typeof aVal === 'string') {
            // Case-insensitive text sorting
            aVal = aVal.toLowerCase();
            bVal = String(bVal).toLowerCase();
        }

        if (aVal < bVal) return sortDirection === 'asc' ? -1 : 1;
        if (aVal > bVal) return sortDirection === 'asc' ? 1 : -1;
        return 0;
    });

    if (loading) {
        return (
            <div className="page-container">
                <div className="loading-container">
                    <div className="loading-spinner"></div>
                    <div className="loading-text">Loading accounts...</div>
                </div>
            </div>
        );
    }

    return (
        <div className="page-container">
            <div className="page-header">
                <h1 className="page-title">Accounts</h1>
                <p className="page-description">Manage your financial accounts</p>

                <div className="header-actions">
                    <button
                        className="btn-import"
                        onClick={() => setShowImportBalancesModal(true)}
                        title="Import From Mail"
                    >
                        📥 Import From Mail
                    </button>
                </div>
            </div>

            <div className="table-container">
                <div className="table-wrapper">
                    <table className="data-table">
                        <thead>
                        <tr>
                            <th onClick={() => handleSort('id')} className="sortable">
                                ID {getSortIcon('id')}
                            </th>
                            <th onClick={() => handleSort('name')} className="sortable">
                                Account Name {getSortIcon('name')}
                            </th>
                            <th onClick={() => handleSort('institution')} className="sortable">
                                Institution {getSortIcon('institution')}
                            </th>
                            <th onClick={() => handleSort('type')} className="sortable">
                                Type {getSortIcon('type')}
                            </th>
                            <th onClick={() => handleSort('alias')} className="sortable">
                                Alias {getSortIcon('alias')}
                            </th>
                            <th onClick={() => handleSort('last_updated')} className="sortable">
                                Last Updated {getSortIcon('last_updated')}
                            </th>
                            <th onClick={() => handleSort('balance')} className="sortable">
                                Balance {getSortIcon('balance')}
                            </th>
                        </tr>
                        </thead>
                        <tbody>
                        {sortedAccounts.map((account) => (
                            <tr key={account.id}>
                                <td className="font-medium">#{account.id}</td>
                                <td>{account.name}</td>
                                <td>{account.institution}</td>
                                <td>{account.type}</td>
                                <td>{account.alias}</td>
                                <td>{account.lastUpdated}</td>
                                <td className={`text-right font-semibold ${account.balance >= 0 ? 'amount-positive' : 'amount-negative'}`}>
                                    {new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' }).format(account.balance)}
                                </td>
                            </tr>
                        ))}
                        </tbody>
                    </table>
                </div>
            </div>
            {showImportBalancesModal && (
                <ImportAccountBalancesModal
                    onClose={() => setShowImportBalancesModal(false)}
                    onCreate={handleImportAccountBalances}
                />
            )}
        </div>
    );
}

export default Accounts;